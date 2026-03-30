package com.emergencias.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import com.emergencias.Alert.AlertSender;
import com.emergencias.model.*;
import com.emergencias.services.GestorCentrosSalud;
//import com.emergencias.services.GestorRegistroLlamadas;

/**
 * Controlador de la vista principal
 * Maneja toda la lógica de eventos de la interfaz
 */

public class MainViewController {

    // ==================== COMPONENTES FXML ====================
    @FXML private Label lblStatus;
    @FXML private Label lblUbicacion;
    @FXML private TitledPane alertasPane;
    @FXML private TitledPane gestionPane;

    // ==================== DATOS DE LA APLICACIÓN ====================
    private UserData usuario;
    private Ubicacion ubicacionActual;
    private AlertSender alertSender;
    private GestorCentrosSalud gestorCentros;

    /**
     * Método que se ejecuta automáticamente al cargar la vista
     */
    @FXML
    public void initialize() {
        System.out.println("Inicializando aplicación...");

        // Inicializar datos
        usuario = new UserData("Usuario", "666777888");
        ubicacionActual = new Ubicacion(40.50, -4.5);
        alertSender = new AlertSender("112");
        gestorCentros = new GestorCentrosSalud();

        // Cargar centros de salud
        boolean cargado = gestorCentros.cargarDesdeJSON("src/com/emergencias/data/centros_salud.json");

        if (cargado) {
            System.out.println("✓ Centros de salud cargados");
        } else {
            System.out.println("⚠ No se pudieron cargar centros de salud");
        }

        // Actualizar interfaz
        actualizarStatus("✓ Sistema listo - Usuario: " + usuario.getNombre());
        lblUbicacion.setText("📍 Ubicación: Lat " + ubicacionActual.getLatitud() +
                ", Lon " + ubicacionActual.getLongitud());

        // Expandir panel de alertas por defecto
        alertasPane.setExpanded(true);
        gestionPane.setExpanded(false);

        System.out.println("✓ Aplicación inicializada correctamente");
    }

    // ==================== EVENTOS DE BOTONES ====================

    /**
     * Botón: 🆘 EMERGENCIA RÁPIDA
     */
    @FXML
    private void handleEmergenciaRapida() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(" 🆘 EMERGENCIA RÁPIDA");
        alert.setHeaderText("¿Enviar alerta de emergencia inmediata?");
        alert.setContentText("Se enviará una alerta al 112 con tu ubicación actual\n" +
                "y tu información médica.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            EmergencyEvent event = new EmergencyEvent("EMERGENCIA RÁPIDA",
                    ubicacionActual, usuario);
            alertSender.sendAlert(event);

            mostrarMensaje("✅ Alerta Enviada",
                    "La emergencia ha sido registrada.\n" +
                            "Los servicios de emergencia han sido notificados.",
                    Alert.AlertType.INFORMATION);

            actualizarStatus("⚠️ Alerta enviada - Esperando respuesta");
        }
    }

    /**
     * Botón: 📱 Enviar Alerta Manual
     */
    @FXML
    private void handleAlertaManual() {
        Stage dialog = new Stage();
        dialog.setTitle("📱 Enviar Alerta Manual");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #fafafa;");

        Label lblTitulo = new Label("Información de la Emergencia");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tipo de emergencia
        Label lblTipo = new Label("Tipo de emergencia:");
        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll("Accidente", "Incendio", "Emergencia Médica",
                "Robo", "Agresión", "Otro");
        cmbTipo.setValue("Accidente");
        cmbTipo.setPrefWidth(300);

        // Descripción
        Label lblDesc = new Label("Descripción (opcional):");
        TextArea txtDesc = new TextArea();
        txtDesc.setPrefHeight(80);
        txtDesc.setPromptText("Describe brevemente la situación...");

        // Ubicación
        Label lblUbicacion = new Label("Ubicación (Latitud, Longitud):");
        HBox ubicacionBox = new HBox(10);
        TextField txtLat = new TextField(String.valueOf(ubicacionActual.getLatitud()));
        TextField txtLon = new TextField(String.valueOf(ubicacionActual.getLongitud()));
        txtLat.setPrefWidth(140);
        txtLon.setPrefWidth(140);
        ubicacionBox.getChildren().addAll(txtLat, txtLon);

        // Botones
        HBox botonesBox = new HBox(10);
        botonesBox.setAlignment(Pos.CENTER);

        Button btnEnviar = new Button("✓ Enviar Alerta");
        btnEnviar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnEnviar.setOnAction(e -> {
            try {
                double lat = Double.parseDouble(txtLat.getText());
                double lon = Double.parseDouble(txtLon.getText());
                Ubicacion ubic = new Ubicacion(lat, lon);

                EmergencyEvent event = new EmergencyEvent(cmbTipo.getValue(), ubic, usuario);
                alertSender.sendAlert(event);

                mostrarMensaje("✅ Alerta Enviada",
                        "La alerta de " + cmbTipo.getValue() + " ha sido registrada.",
                        Alert.AlertType.INFORMATION);
                actualizarStatus("⚠️ Alerta de " + cmbTipo.getValue() + " enviada");
                dialog.close();
            } catch (NumberFormatException ex) {
                mostrarMensaje("❌ Error",
                        "Las coordenadas deben ser números válidos",
                        Alert.AlertType.ERROR);
            }
        });

        Button btnCancelar = new Button("✗ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnCancelar.setOnAction(e -> dialog.close());

        botonesBox.getChildren().addAll(btnEnviar, btnCancelar);

        layout.getChildren().addAll(lblTitulo, lblTipo, cmbTipo,
                lblDesc, txtDesc,
                lblUbicacion, ubicacionBox, botonesBox);

        javafx.scene.Scene scene = new javafx.scene.Scene(layout, 450, 450);
        dialog.setScene(scene);
        dialog.show();
    }

    /**
     * Botón: 👤 Perfil Médico
     */
    @FXML
    private void handlePerfilMedico() {
        Stage dialog = new Stage();
        dialog.setTitle("👤 Perfil Médico");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #fafafa;");

        Label lblTitulo = new Label("Información Médica del Usuario");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tipo de sangre
        Label lblSangre = new Label("Tipo de sangre:");
        ComboBox<String> cmbSangre = new ComboBox<>();
        cmbSangre.getItems().addAll("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        cmbSangre.setValue(usuario.getPerfilMedico().getTipoSangre());
        cmbSangre.setPrefWidth(200);

        // Alergias
        Label lblAlergias = new Label("Alergias:");
        TextField txtAlergias = new TextField();
        txtAlergias.setPromptText("Ej: Penicilina, Polen");

        // Medicamentos
        Label lblMedicamentos = new Label("Medicamentos actuales:");
        TextField txtMedicamentos = new TextField();
        txtMedicamentos.setPromptText("Ej: Aspirina, Insulina");

        // Condiciones médicas
        Label lblCondiciones = new Label("Condiciones médicas:");
        TextArea txtCondiciones = new TextArea();
        txtCondiciones.setPrefHeight(60);
        txtCondiciones.setPromptText("Ej: Diabetes, Hipertensión");

        // Contacto de emergencia
        Label lblContacto = new Label("Contacto de emergencia:");
        TextField txtContactoNombre = new TextField();
        txtContactoNombre.setPromptText("Nombre");
        TextField txtContactoTel = new TextField();
        txtContactoTel.setPromptText("Teléfono");

        // Botones
        HBox botonesBox = new HBox(10);
        botonesBox.setAlignment(Pos.CENTER);

        Button btnGuardar = new Button("💾 Guardar");
        btnGuardar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnGuardar.setOnAction(e -> {
            usuario.getPerfilMedico().setTipoSangre(cmbSangre.getValue());

            if (!txtAlergias.getText().isEmpty()) {
                usuario.getPerfilMedico().agregarAlergia(txtAlergias.getText());
            }
            if (!txtMedicamentos.getText().isEmpty()) {
                usuario.getPerfilMedico().agregarMedicamento(txtMedicamentos.getText());
            }
            if (!txtCondiciones.getText().isEmpty()) {
                usuario.getPerfilMedico().agregarCondicion(txtCondiciones.getText());
            }
            if (!txtContactoNombre.getText().isEmpty() && !txtContactoTel.getText().isEmpty()) {
                usuario.getPerfilMedico().setContactoEmergencia(
                        txtContactoNombre.getText(),
                        txtContactoTel.getText()
                );
            }

            mostrarMensaje("✅ Guardado",
                    "Perfil médico actualizado correctamente",
                    Alert.AlertType.INFORMATION);
            dialog.close();
        });

        Button btnCancelar = new Button("✗ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnCancelar.setOnAction(e -> dialog.close());

        botonesBox.getChildren().addAll(btnGuardar, btnCancelar);

        layout.getChildren().addAll(
                lblTitulo,
                lblSangre, cmbSangre,
                lblAlergias, txtAlergias,
                lblMedicamentos, txtMedicamentos,
                lblCondiciones, txtCondiciones,
                lblContacto, txtContactoNombre, txtContactoTel,
                botonesBox
        );

        javafx.scene.Scene scene = new javafx.scene.Scene(layout, 450, 550);
        dialog.setScene(scene);
        dialog.show();
    }

    /**
     * Botón: 🏥 Centros de Salud
     */
    @FXML
    private void handleCentrosSalud() {
        Stage dialog = new Stage();
        dialog.setTitle("🏥 Centros de Salud Cercanos");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #fafafa;");

        Label lblTitulo = new Label("Centros de Salud Cercanos a tu Ubicación");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Lista de centros
        ListView<String> listaCentros = new ListView<>();

        var centrosCercanos = gestorCentros.obtenerCentrosCercanos(ubicacionActual, 10);

        if (centrosCercanos.isEmpty()) {
            listaCentros.getItems().add("⚠️ No se encontraron centros de salud cercanos");
        } else {
            for (int i = 0; i < centrosCercanos.size(); i++) {
                CentroSalud centro = centrosCercanos.get(i);
                double dist = centro.calcularDistancia(ubicacionActual);
                listaCentros.getItems().add(
                        String.format("%d. 🏥 %s\n   📍 %s - %.2f km\n   📞 %s\n",
                                (i + 1),
                                centro.getNombre(),
                                centro.getMunicipio(),
                                dist,
                                centro.getTelefono())
                );
            }
        }

        listaCentros.setPrefHeight(400);

        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnCerrar.setOnAction(e -> dialog.close());

        layout.getChildren().addAll(lblTitulo, listaCentros, btnCerrar);

        javafx.scene.Scene scene = new javafx.scene.Scene(layout, 650, 550);
        dialog.setScene(scene);
        dialog.show();
    }

    /**
     * Botón: 📞 Registro de Llamadas
     */
    @FXML
    private void handleRegistroLlamadas() {
        Stage dialog = new Stage();
        dialog.setTitle("📞 Registro de Llamadas");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #fafafa;");

        Label lblTitulo = new Label("Historial de Llamadas de Emergencia");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextArea txtRegistros = new TextArea();
        txtRegistros.setEditable(false);
        txtRegistros.setPrefHeight(400);
        txtRegistros.setStyle("-fx-font-family: 'Consolas', monospace; " +
                "-fx-font-size: 12px;");

        //GestorRegistroLlamadas gestor = alertSender.getGestorRegistro();

        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("           📞 REGISTRO DE LLAMADAS DE EMERGENCIA\n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");
        //sb.append("Total de llamadas registradas: ").append(gestor.getTotalRegistros()).append("\n\n");

        //if (gestor.getTotalRegistros() == 0) {
            //sb.append("⚠️ No hay llamadas registradas todavía.\n");
           //sb.append("\nCuando envíes una alerta, se guardará aquí automáticamente.\n");
        //} else {
            //for (var registro : gestor.getRegistros()) {
                //sb.append("───────────────────────────────────────────────────────────\n");
                //sb.append(registro.toString()).append("\n");
            //}
            //sb.append("═══════════════════════════════════════════════════════════\n");
        //}

        //txtRegistros.setText(sb.toString());

        //Button btnCerrar = new Button("Cerrar");
        //btnCerrar.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white; " +
                //"-fx-font-weight: bold; -fx-padding: 10px 20px;");
        //btnCerrar.setOnAction(e -> dialog.close());

        //layout.getChildren().addAll(lblTitulo, txtRegistros, btnCerrar);

        //javafx.scene.Scene scene = new javafx.scene.Scene(layout, 750, 550);
        //dialog.setScene(scene);
        //dialog.show();
    }

    /**
     * Botón: ⚙️ Datos de Usuario
     */
    @FXML
    private void handleDatosUsuario() {
        Stage dialog = new Stage();
        dialog.setTitle("⚙️ Configuración de Usuario");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #fafafa;");

        Label lblTitulo = new Label("Datos del Usuario");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label lblNombre = new Label("Nombre completo:");
        TextField txtNombre = new TextField(usuario.getNombre());
        txtNombre.setPromptText("Escribe tu nombre");

        Label lblTelefono = new Label("Teléfono de contacto:");
        TextField txtTelefono = new TextField(usuario.getTelefono());
        txtTelefono.setPromptText("Ej: 666777888");

        HBox botonesBox = new HBox(10);
        botonesBox.setAlignment(Pos.CENTER);

        Button btnGuardar = new Button("💾 Guardar Cambios");
        btnGuardar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnGuardar.setOnAction(e -> {
            if (txtNombre.getText().trim().isEmpty() || txtTelefono.getText().trim().isEmpty()) {
                mostrarMensaje("⚠️ Campos incompletos",
                        "Por favor, completa todos los campos",
                        Alert.AlertType.WARNING);
            } else {
                usuario = new UserData(txtNombre.getText(), txtTelefono.getText());
                actualizarStatus("✓ Usuario actualizado: " + usuario.getNombre());
                mostrarMensaje("✅ Guardado",
                        "Datos de usuario actualizados correctamente",
                        Alert.AlertType.INFORMATION);
                dialog.close();
            }
        });

        Button btnCancelar = new Button("✗ Cancelar");
        btnCancelar.setStyle("-fx-background-color: #607D8B; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 10px 20px;");
        btnCancelar.setOnAction(e -> dialog.close());

        botonesBox.getChildren().addAll(btnGuardar, btnCancelar);

        layout.getChildren().addAll(lblTitulo, lblNombre, txtNombre,
                lblTelefono, txtTelefono, botonesBox);

        javafx.scene.Scene scene = new javafx.scene.Scene(layout, 450, 280);
        dialog.setScene(scene);
        dialog.show();
    }

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Muestra un mensaje emergente
     */
    private void mostrarMensaje(String titulo, String contenido, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    /**
     * Actualiza la barra de estado
     */
    private void actualizarStatus(String mensaje) {
        lblStatus.setText(mensaje);
    }


}

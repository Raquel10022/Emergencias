package com.emergencias.gui;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación JavaFX
 * Carga el archivo FXML y aplica los estilos CSS
 */
public class EmergencyApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Cargar archivo FXML
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("MainView.fxml")
            );
            Parent root = loader.load();

            // Crear escena
            Scene scene = new Scene(root, 800, 600);

            // Aplicar estilos CSS
            String css = getClass().getResource("styles.css").toExternalForm();
            scene.getStylesheets().add(css);

            // Configurar ventana principal
            primaryStage.setTitle("🚨 Sistema de Emergencias");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();

        } catch (Exception e) {
            System.err.println("Error al cargar la aplicación:");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
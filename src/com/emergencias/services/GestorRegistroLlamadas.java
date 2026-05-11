package com.emergencias.services;



import com.emergencias.model.RegistroLlamada;
import com.emergencias.model.UserData;
import com.emergencias.model.Ubicacion;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Gestor para manejar el registro de llamadas de emergencia en JSON
 */
public class GestorRegistroLlamadas {
    private ArrayList<RegistroLlamada> registros;
    private static final String RUTA_ARCHIVO = "data/registro_llamadas.json";

    public GestorRegistroLlamadas() {
        this.registros = new ArrayList<>();
        cargarRegistros();
    }

    /**
     * Registra una nueva llamada de emergencia
     */
    public RegistroLlamada registrarLlamada(String tipoEmergencia, UserData usuario,
                                            Ubicacion ubicacion, int nivelGravedad,
                                            String centroAsignado) {
        RegistroLlamada registro = new RegistroLlamada(
                tipoEmergencia, usuario, ubicacion, nivelGravedad, centroAsignado
        );

        registros.add(registro);
        guardarRegistros();

        System.out.println("📝 Llamada registrada con ID: " + registro.getId());
        return registro;
    }

    /**
     * Guarda todos los registros en archivo JSON
     */
    public boolean guardarRegistros() {
        try {
            // Crear carpeta data si no existe
            File carpeta = new File("data");
            if (!carpeta.exists()) {
                carpeta.mkdir();
            }

            // Crear el JSON manualmente
            StringBuilder json = new StringBuilder();
            json.append("[\n");

            for (int i = 0; i < registros.size(); i++) {
                json.append("  ").append(registros.get(i).toJSON());
                if (i < registros.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }

            json.append("]");

            // Escribir archivo
            FileWriter writer = new FileWriter(RUTA_ARCHIVO);
            writer.write(json.toString());
            writer.close();

            return true;

        } catch (IOException e) {
            System.out.println("❌ Error al guardar registros: " + e.getMessage());
            return false;
        }
    }

    /**
     * Carga los registros desde el archivo JSON
     */
    public boolean cargarRegistros() {
        try {
            File archivo = new File(RUTA_ARCHIVO);
            if (!archivo.exists()) {
                System.out.println("ℹ️ No existe archivo de registros previo. Se creará uno nuevo.");
                return false;
            }

            String contenido = new String(Files.readAllBytes(Paths.get(RUTA_ARCHIVO)));

            // Parseo manual simple
            registros.clear();

            // Dividir por objetos
            String[] objetos = contenido.split("\\},\\s*\\{");

            for (String obj : objetos) {
                obj = obj.replace("[", "").replace("]", "")
                        .replace("{", "").replace("}", "").trim();

                if (obj.isEmpty()) continue;

                RegistroLlamada registro = parsearRegistro(obj);
                if (registro != null) {
                    registros.add(registro);
                }
            }

            System.out.println("✓ Se cargaron " + registros.size() + " registros de llamadas");
            return true;

        } catch (IOException e) {
            System.out.println("⚠️ No se pudieron cargar registros previos");
            return false;
        }
    }

    /**
     * Parsea un registro desde texto JSON
     */
    private RegistroLlamada parsearRegistro(String json) {
        try {
            String id = extraerValor(json, "id");
            String fecha = extraerValor(json, "fecha");
            String hora = extraerValor(json, "hora");
            String tipo = extraerValor(json, "tipoEmergencia");
            String nombre = extraerValor(json, "nombreUsuario");
            String telefono = extraerValor(json, "telefonoUsuario");
            String centro = extraerValor(json, "centroAsignado");
            String estado = extraerValor(json, "estado");
            String obs = extraerValor(json, "observaciones");

            int gravedad = extraerNumero(json, "nivelGravedad");
            double lat = extraerDecimal(json, "latitud");
            double lon = extraerDecimal(json, "longitud");

            // Crear registro temporal
            UserData userTemp = new UserData(nombre, telefono);
            Ubicacion ubicTemp = new Ubicacion(lat, lon);

            RegistroLlamada registro = new RegistroLlamada(tipo, userTemp, ubicTemp, gravedad, centro);
            registro.setId(id);
            registro.setFecha(fecha);
            registro.setHora(hora);
            registro.setEstado(estado);
            registro.setObservaciones(obs);

            return registro;

        } catch (Exception e) {
            return null;
        }
    }

    private String extraerValor(String json, String campo) {
        try {
            String patron = "\"" + campo + "\"\\s*:\\s*\"([^\"]*?)\"";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(patron);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception e) {
            // Ignorar
        }
        return "";
    }

    private int extraerNumero(String json, String campo) {
        try {
            String patron = "\"" + campo + "\"\\s*:\\s*(\\d+)";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(patron);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return Integer.parseInt(m.group(1));
            }
        } catch (Exception e) {
            // Ignorar
        }
        return 0;
    }

    private double extraerDecimal(String json, String campo) {
        try {
            String patron = "\"" + campo + "\"\\s*:\\s*([\\-\\d\\.]+)";
            java.util.regex.Pattern p = java.util.regex.Pattern.compile(patron);
            java.util.regex.Matcher m = p.matcher(json);
            if (m.find()) {
                return Double.parseDouble(m.group(1));
            }
        } catch (Exception e) {
            // Ignorar
        }
        return 0.0;
    }

    /**
     * Busca registros por fecha
     */
    public ArrayList<RegistroLlamada> buscarPorFecha(String fecha) {
        ArrayList<RegistroLlamada> resultados = new ArrayList<>();
        for (RegistroLlamada reg : registros) {
            if (reg.getFecha().equals(fecha)) {
                resultados.add(reg);
            }
        }
        return resultados;
    }

    /**
     * Busca registros por tipo de emergencia
     */
    public ArrayList<RegistroLlamada> buscarPorTipo(String tipo) {
        ArrayList<RegistroLlamada> resultados = new ArrayList<>();
        for (RegistroLlamada reg : registros) {
            if (reg.getTipoEmergencia().toLowerCase().contains(tipo.toLowerCase())) {
                resultados.add(reg);
            }
        }
        return resultados;
    }

    /**
     * Obtiene todos los registros
     */
    public ArrayList<RegistroLlamada> getRegistros() {
        return registros;
    }

    /**
     * Obtiene el total de registros
     */
    public int getTotalRegistros() {
        return registros.size();
    }
}

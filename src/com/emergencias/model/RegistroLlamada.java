package com.emergencias.model;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Clase que representa un registro individual de una llamada de emergencia
 */
public class RegistroLlamada {
    private String id;
    private String fecha;
    private String hora;
    private String tipoEmergencia;
    private String nombreUsuario;
    private String telefonoUsuario;
    private double latitud;
    private double longitud;
    private String municipio;
    private int nivelGravedad;
    private String estado;
    private String centroAsignado;
    private String observaciones;

    /**
     * Constructor completo
     */
    public RegistroLlamada(String tipoEmergencia, UserData usuario, Ubicacion ubicacion,
                           int nivelGravedad, String centroAsignado) {
        this.id = generarID();

        LocalDateTime ahora = LocalDateTime.now();
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter formatoHora = DateTimeFormatter.ofPattern("HH:mm:ss");

        this.fecha = ahora.format(formatoFecha);
        this.hora = ahora.format(formatoHora);
        this.tipoEmergencia = tipoEmergencia;
        this.nombreUsuario = usuario.getNombre();
        this.telefonoUsuario = usuario.getTelefono();
        this.latitud = ubicacion.getLatitud();
        this.longitud = ubicacion.getLongitud();
        this.municipio = "Desconocido";
        this.nivelGravedad = nivelGravedad;
        this.estado = "REGISTRADA";
        this.centroAsignado = centroAsignado != null ? centroAsignado : "Sin asignar";
        this.observaciones = "";
    }

    /**
     * Genera un ID único para la llamada
     */
    private String generarID() {
        return "EMG-" + System.currentTimeMillis();
    }

    // ==================== GETTERS Y SETTERS ====================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getTipoEmergencia() { return tipoEmergencia; }
    public void setTipoEmergencia(String tipoEmergencia) { this.tipoEmergencia = tipoEmergencia; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getTelefonoUsuario() { return telefonoUsuario; }
    public void setTelefonoUsuario(String telefonoUsuario) { this.telefonoUsuario = telefonoUsuario; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }

    public int getNivelGravedad() { return nivelGravedad; }
    public void setNivelGravedad(int nivelGravedad) { this.nivelGravedad = nivelGravedad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCentroAsignado() { return centroAsignado; }
    public void setCentroAsignado(String centroAsignado) { this.centroAsignado = centroAsignado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    /**
     * Convierte el registro a formato JSON manual
     */
    public String toJSON() {
        return "{\n" +
                "    \"id\": \"" + id + "\",\n" +
                "    \"fecha\": \"" + fecha + "\",\n" +
                "    \"hora\": \"" + hora + "\",\n" +
                "    \"tipoEmergencia\": \"" + tipoEmergencia + "\",\n" +
                "    \"nombreUsuario\": \"" + nombreUsuario + "\",\n" +
                "    \"telefonoUsuario\": \"" + telefonoUsuario + "\",\n" +
                "    \"ubicacion\": {\n" +
                "        \"latitud\": " + latitud + ",\n" +
                "        \"longitud\": " + longitud + ",\n" +
                "        \"municipio\": \"" + municipio + "\"\n" +
                "    },\n" +
                "    \"nivelGravedad\": " + nivelGravedad + ",\n" +
                "    \"estado\": \"" + estado + "\",\n" +
                "    \"centroAsignado\": \"" + centroAsignado + "\",\n" +
                "    \"observaciones\": \"" + observaciones + "\"\n" +
                "}";
    }

    @Override
    public String toString() {
        return String.format("[%s %s] %s - %s - Gravedad: %d - Estado: %s",
                fecha, hora, id, tipoEmergencia, nivelGravedad, estado);
    }
}

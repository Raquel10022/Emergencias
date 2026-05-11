package com.emergencias.Alert;

import com.emergencias.model.EmergencyEvent;
import com.emergencias.model.UserData;
import com.emergencias.services.GestorRegistroLlamadas;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class AlertSender {
    private String destino;
    private GestorRegistroLlamadas gestorRegistro; // ← Importante

    public AlertSender(String destino) {
        this.destino = destino;
        this.gestorRegistro = new GestorRegistroLlamadas(); // ← Importante
    }

    public void sendAlert(EmergencyEvent event) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("🚨 ENVIANDO ALERTA A " + destino);
        System.out.println("=".repeat(60));
        System.out.println(event);

        // Registrar la llamada en JSON
        gestorRegistro.registrarLlamada(
                event.getTipoEmergencia(),
                event.getDatosUsuario(),
                event.getUbicacion(),
                3,
                destino
        );

        UserData usuario = event.getDatosUsuario();
        if (usuario.getPerfilMedico().estaCompleto()) {
            System.out.println(usuario.getPerfilMedico().getInformacionCritica());
        }

        System.out.println("=".repeat(60));

        registrarEnLog(event, usuario);
    }

    private void registrarEnLog(EmergencyEvent event, UserData usuario) {
        try {
            File carpetaLogs = new File("logs");
            if (!carpetaLogs.exists()) {
                carpetaLogs.mkdir();
            }

            FileWriter fw = new FileWriter("logs/log.txt", true);
            fw.write(event.toString() + "\n");

            if (usuario.getPerfilMedico().estaCompleto()) {
                fw.write("   " + usuario.getPerfilMedico().toString() + "\n");
            }
            fw.write("\n");
            fw.close();

        } catch (IOException e) {
            System.out.println("Error al escribir en log: " + e.getMessage());
        }
    }

    public void notifyContacts(EmergencyEvent event) {
        UserData usuario = event.getDatosUsuario();
        System.out.println("\n📱 Notificando contactos: " + usuario);

        String contacto = usuario.getPerfilMedico().getContactoEmergencia();
        if (!contacto.equals("No especificado")) {
            System.out.println("   ✓ Notificando a: " + contacto +
                    " (" + usuario.getPerfilMedico().getTelefonoEmergencia() + ")");
        }
    }

    // ← Importante: método para acceder al gestor
    public GestorRegistroLlamadas getGestorRegistro() {
        return gestorRegistro;
    }
}

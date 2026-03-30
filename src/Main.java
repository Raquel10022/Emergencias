import com.emergencias.Alert.AlertSender;
import com.emergencias.controller.EmergencyManager;
import com.emergencias.detector.EmergencyDetector;
import com.emergencias.model.EmergencyEvent;
import com.emergencias.model.Ubicacion;
import com.emergencias.model.UserData;
import com.emergencias.model.PerfilMedico;
import com.emergencias.model.CentroSalud;
import com.emergencias.services.GestorCentrosSalud;

import java.sql.SQLOutput;
import java.util.Scanner;
import java.util.ArrayList;
import com.emergencias.model.PerfilMedico;
// Clase principal que ejecuta el sistema de gestion de emergencia.

public class Main {
    private static GestorCentrosSalud gestorCentros;
    // Variable global para el gestor de centros
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Inicializar gestor de centros de salud
        gestorCentros = new GestorCentrosSalud();

        // Cargar datos desde el archivo JSON
        System.out.println("Cargando centos de Salud...");

        // Intentar diferentes rutas posibles
        boolean cargado = gestorCentros.cargarDesdeJSON("src/com/emergencias/data/centros_salud.json");

        if (cargado) {
            System.out.println(" Centros de salud cargados correctamente");
        } else {
            System.out.println(" No se pudo cargar el archivo JSON");
        }


        UserData user = new UserData("Maria" , "678524080");// Inicializacion datos de usuario por defecto

        Ubicacion ubicacionInicial = new Ubicacion(40.50,-4.5);// Crear ubicacion inicial de sistema

        EmergencyDetector detector = new EmergencyDetector(3, ubicacionInicial); // Configurar el detector de umbral y la ubicacion inicial
        AlertSender sender = new AlertSender("112");// Configurar el emisor de alertas con destino al 112
        EmergencyManager manager = new EmergencyManager(detector, sender);// Crear gestor de emergencias que coordina detector y emisor


        int opcion;// Bucle principal del menu
        do {

            // Opciones del menu
            System.out.println("\n*** SISTEMA DE EMERGENCIAS***");
            System.out.println("1. Emergencia");
            System.out.println("2. Enviar alerta Manual");
            System.out.println("3. Notificar contactos");
            System.out.println("4. Cambiar datos de usuario");
            System.out.println("5. Umbral de gravedad");
            System.out.println("6. Perfil medico ");
            System.out.println("7. Menu centros de Salud");
            System.out.println("0. Salir");
            System.out.println("Seleccione Opcion: ");

            while (!sc.hasNextInt()) {  // validar que la entrada sea un numero
                System.out.println("Entrada invalida. Introduzca un numero");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine();  // Limpiar Buffer
            switch (opcion) {
                case 1:
                    manager.startSystem(user);  // Iniciar el sistema de detencion automática
                   // break;//
                case 2: {
                    System.out.println("Introduzca  el tipo de emergencia");  // Enviar alerta manual con el tipo de emergencia
                    String tipo = sc.nextLine();
                    // Solicitar coordenadas de emergencias
                    System.out.println("Introduzca latitud");
                    double lat = sc.nextDouble();
                    System.out.println("Introduzca longitud");
                    double lon = sc.nextDouble();
                    sc.nextLine();

                    // Crear ubicación y evento de emergencia
                    Ubicacion ubicacion = new Ubicacion(lat,lon);
                    EmergencyEvent event = new EmergencyEvent(tipo, ubicacion, user);
                    sender.sendAlert(event);  // Enviar alerta
                    //break;//
                }
                case 3: {

                    // Notificar a contactos de emergencia
                    EmergencyEvent event = new EmergencyEvent("Accidente", detector.getUbicacionInicial(), user);
                    sender.notifyContacts(event);
                    //break;//
                }
                case 4: { // Actualizar información del usuario
                    System.out.println("Nombre: ");
                    String nombre = sc.nextLine();
                    System.out.println("Telefono: ");
                    String telefono = sc.nextLine();
                    // Crear un nuevo objeto UserData con los datos actualizados
                    user = new UserData(nombre, telefono);
                    System.out.println("Datos de usuario actualizados");
                    //break;//

                }
                case 5: {
                    // Modificar nivel de gravedad del detector
                    System.out.println("Ingrese el umbral de gravedad: ");
                    int nuevoUmbral = sc.nextInt();
                    sc.nextLine();

                    //Crear nuevo detector con el umbral actualizado
                    detector = new EmergencyDetector(nuevoUmbral, detector.getUbicacionInicial());
                    manager = new EmergencyManager(detector, sender);
                    System.out.println("Umbral actualizado a: " + nuevoUmbral);

                    // Proporcional recomendación según el nivel de umbral
                    if(nuevoUmbral>=3 && nuevoUmbral <=5){
                        System.out.println("Urgente: Se enviara una ambulancia");
                    }else if(nuevoUmbral <3){
                        System.out.println("Dirijase al centro de salud mas cercano");
                    }else{
                        System.out.println("Umbral muy alto ");
                    }
                    break;
                }
                case 6:{
                    gestionarPerfilMedico(sc, user.getPerfilMedico());
                    break;
                }
                case 7:{
                    // Menu de centros de salud
                    menuCentrosSalud(sc, detector.getUbicacionInicial());
                    break;
                }
                case 0:
                    System.out.println("Saliendo ......");
                    break;
                default:
                    System.out.println(" Opcion incorrecta");
                    break;
            }
        } while (opcion != 0); // Continuar hasta que el usuario seleccione salir

        sc.close();


    }
    // Nuevo menu para gestionar los centros de salud
    private static void menuCentrosSalud(Scanner sc, Ubicacion ubicacionActual) {
        int opcion;
        do {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("  CENTROS DE SALUD");
            System.out.println("=".repeat(50));
            System.out.println("1. Buscar centro más cercano");
            System.out.println("2. Ver centros cercanos (5 más próximos)");
            System.out.println("3. Buscar por municipio");
            System.out.println("4. Buscar por nombre");
            System.out.println("5. Ver todos los centros");
            System.out.println("0. Volver");
            System.out.println("=".repeat(50));
            System.out.print("Seleccione Opción: ");

            while (!sc.hasNextInt()) {
                System.out.println(" Entrada inválida");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1: {
                    CentroSalud cercano = gestorCentros.encontrarMasCercano(ubicacionActual);
                    if (cercano != null) {
                        cercano.mostrarInfo();
                        double distancia = cercano.calcularDistancia(ubicacionActual);
                        System.out.printf("📏 Distancia: %.2f km\n", distancia);
                    } else {
                        System.out.println(" No se encontraron centros");
                    }
                    break;
                }

                case 2: {
                    ArrayList<CentroSalud> cercanos =
                            gestorCentros.obtenerCentrosCercanos(ubicacionActual, 5);

                    System.out.println("\n 5 CENTROS MÁS CERCANOS:");
                    for (int i = 0; i < cercanos.size(); i++) {
                        CentroSalud centro = cercanos.get(i);
                        double distancia = centro.calcularDistancia(ubicacionActual);
                        System.out.printf("\n%d. %s - %s\n",
                                (i + 1), centro.getNombre(), centro.getMunicipio());
                        System.out.printf("   📏 %.2f km |  %s\n",
                                distancia, centro.getTelefono());
                    }
                    break;
                }

                case 3: {
                    System.out.print("Nombre del municipio: ");
                    String municipio = sc.nextLine();
                    ArrayList<CentroSalud> resultados =
                            gestorCentros.buscarPorMunicipio(municipio);

                    if (resultados.isEmpty()) {
                        System.out.println(" No se encontraron centros en " + municipio);
                    } else {
                        System.out.println("\n Centros en " + municipio + ":");
                        for (CentroSalud centro : resultados) {
                            System.out.println("  • " + centro);
                        }
                    }
                    break;
                }

                case 4: {
                    System.out.print("Nombre del centro: ");
                    String nombre = sc.nextLine();
                    ArrayList<CentroSalud> resultados =
                            gestorCentros.buscarPorNombre(nombre);

                    if (resultados.isEmpty()) {
                        System.out.println(" No se encontraron centros");
                    } else {
                        for (CentroSalud centro : resultados) {
                            centro.mostrarInfo();
                        }
                    }
                    break;
                }

                case 5:
                    gestorCentros.mostrarTodos();
                    break;

                case 0:
                    System.out.println("← Volviendo...");
                    break;

                default:
                    System.out.println(" Opción incorrecta");
            }
        } while (opcion != 0);
    }

    private static void gestionarPerfilMedico(Scanner sc, PerfilMedico perfil) {

        int opcion;
        do {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("        GESTIÓN DE PERFIL MÉDICO");
            System.out.println("=".repeat(50));
            System.out.println("1. Ver perfil médico completo");
            System.out.println("2. Configurar tipo de sangre");
            System.out.println("3. Gestionar alergias");
            System.out.println("4. Gestionar medicamentos");
            System.out.println("5. Gestionar condiciones médicas");
            System.out.println("6. Configurar contacto de emergencia");
            System.out.println("7. Configurar seguro médico");
            System.out.println("0. Volver al menú principal");
            System.out.println("=".repeat(50));
            System.out.print("Seleccione Opción: ");

            while (!sc.hasNextInt()) {
                System.out.println(" Entrada inválida");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine(); // Limpiar buffer

            switch (opcion) {
                case 1:
                    // Ver perfil completo
                    perfil.mostrarPerfil();
                    break;

                case 2:
                    // Configurar tipo de sangre
                    System.out.print("Tipo de sangre (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
                    String tipo = sc.nextLine();
                    perfil.setTipoSangre(tipo);
                    System.out.println("✓ Tipo de sangre actualizado");
                    break;
                case 3:
                    // Gestionar alergias
                    gestionarLista(sc, perfil, "alergia");
                    break;

                case 4:
                    // Gestionar medicamentos
                    gestionarLista(sc, perfil, "medicamento");
                    break;

                case 5:
                    // Gestionar condiciones médicas
                    gestionarLista(sc, perfil, "condicion");
                    break;
                case 6:
                    // Configurar contacto de emergencia
                    System.out.print("Nombre del contacto de emergencia: ");
                    String nombre = sc.nextLine();
                    System.out.print("Teléfono del contacto: ");
                    String telefono = sc.nextLine();
                    perfil.setContactoEmergencia(nombre, telefono);
                    System.out.println("✓ Contacto de emergencia actualizado");
                    break;

                case 7:
                    // Configurar seguro médico
                    System.out.print("Número de seguro médico: ");
                    String seguro = sc.nextLine();
                    perfil.setSeguroMedico(seguro);
                    System.out.println("✓ Seguro médico actualizado");
                    break;
                case 0:
                    System.out.println("← Volviendo al menú principal...");
                    break;

                default:
                    System.out.println(" Opción incorrecta");
            }
            // Pausa para leer
            if (opcion != 0 && opcion >= 1 && opcion <= 7) {
                System.out.print("\nPresiona ENTER para continuar...");
                sc.nextLine();
            }

        } while (opcion != 0);
    }

    private static void gestionarLista(Scanner sc, PerfilMedico perfil, String tipo) {
        System.out.println("\n" + "-".repeat(40));
        System.out.println("Gestionar " + tipo + "s");
        System.out.println("-".repeat(40));
        System.out.println("1. Añadir " + tipo);
        System.out.println("2. Eliminar " + tipo);
        System.out.println("3. Ver lista de " + tipo + "s");
        System.out.print("Opción: ");

        int opcion = sc.nextInt();
        sc.nextLine(); // Limpiar buffer

        switch (opcion) {
            case 1:
                // Añadir
                System.out.print("Nombre del/la " + tipo + ": ");
                String item = sc.nextLine();

                if (tipo.equals("alergia")) {
                    perfil.agregarAlergia(item);
                } else if (tipo.equals("medicamento")) {
                    perfil.agregarMedicamento(item);
                } else if (tipo.equals("condicion")) {
                    perfil.agregarCondicion(item);
                }
                break;

            case 2:
                // Eliminar
                System.out.print("Nombre del/la " + tipo + " a eliminar: ");
                item = sc.nextLine();

                if (tipo.equals("alergia")) {
                    perfil.eliminarAlergia(item);
                } else if (tipo.equals("medicamento")) {
                    perfil.eliminarMedicamento(item);
                } else if (tipo.equals("condicion")) {
                    perfil.eliminarCondicion(item);
                }
                break;

            case 3:
                // Ver lista
                System.out.println("\n Lista de " + tipo + "s:");
                ArrayList<String> lista;

                if (tipo.equals("alergia")) {
                    lista = perfil.getAlergias();
                } else if (tipo.equals("medicamento")) {
                    lista = perfil.getMedicamentos();
                } else {
                    lista = perfil.getCondicionesMedicas();
                }

                if (lista.isEmpty()) {
                    System.out.println("   No hay " + tipo + "s registradas");
                } else {
                    for (String s : lista) {
                        System.out.println("  • " + s);
                    }
                }
                break;

            default:
                System.out.println(". Opción incorrecta");
        }

    }
}
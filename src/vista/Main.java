package vista;

import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import java.util.Scanner;
import modelo.Dependencia;
import modelo.Solicitud;
import modelo.Usuario;
import modelo.Ventanilla;
import pruebas.PruebasUnitariasSemana2;
import pruebas.PruebasUnitariasSemana3;
import servicios.BenchmarkSemana2;
import servicios.BenchmarkSemana3;
import servicios.ContextoSIGAU;
import servicios.GestorAutenticacion;
import servicios.GestorHistorial;
import servicios.GestorSolicitudes;
import servicios.GestorUsuarios;

/**
 * Interfaz de consola de SIGAU v2.1 con autenticacion previa (Login / Sign Up)
 * y aislamiento estricto de menus segun el rol autenticado.
 */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ContextoSIGAU contexto = new ContextoSIGAU();
    private static final GestorUsuarios gestorUsuarios = contexto.getGestorUsuarios();
    private static final GestorSolicitudes gestorSolicitudes = contexto.getGestorSolicitudes();
    private static final GestorAutenticacion gestorAuth = contexto.getGestorAutenticacion();

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n=================================================================");
            System.out.println("  SISTEMA INTELIGENTE DE ATENCIÓN UNIVERSITARIA (SIGAU - v2.1)");
            System.out.println("  Acceso Seguro por Roles (Login / Sign Up)");
            System.out.println("=================================================================");
            System.out.println("  1. Iniciar Sesión (Login)");
            System.out.println("  2. Registrarse (Sign Up)");
            System.out.println("  0. Salir");
            System.out.print("Ingrese una opción: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> flujoLogin();
                case 2 -> flujoSignUp();
                case 0 -> System.out.println("Cerrando SIGAU v2.1...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    private static void flujoLogin() {
        System.out.print("\nCédula / ID o Correo institucional: ");
        String id = sc.nextLine().trim();
        System.out.print("Contraseña: ");
        String clave = sc.nextLine();

        Usuario u = gestorAuth.iniciarSesion(id, clave);
        if (u == null) {
            System.out.println("[Error] Credenciales incorrectas.");
            return;
        }
        System.out.println("\nBienvenido/a, " + u.getNombre() + " [" + u.getRol() + "].");
        if ("ESTUDIANTE".equals(u.getRol())) {
            menuEstudiante(u);
        } else {
            menuPersonal(u);
        }
        gestorAuth.cerrarSesion();
        System.out.println("Sesión cerrada correctamente.");
    }

    private static void flujoSignUp() {
        System.out.println("\n--- [REGISTRO DE NUEVA CUENTA] ---");
        System.out.println("  1. Estudiante");
        System.out.println("  2. Personal de Atención (requiere código institucional)");
        System.out.print("Tipo de cuenta: ");
        int tipo = leerEntero();
        if (tipo != 1 && tipo != 2) return;

        System.out.print("Cédula / ID: "); String id = sc.nextLine().trim();
        System.out.print("Nombre completo: "); String nom = sc.nextLine().trim();
        System.out.print("Correo institucional: "); String cor = sc.nextLine().trim();
        System.out.print("Contraseña (mín. 4 caracteres): "); String clave = sc.nextLine();

        try {
            if (tipo == 1) {
                System.out.print("Carrera: "); String car = sc.nextLine().trim();
                System.out.print("Semestre (1-12): "); int sem = leerEntero();
                gestorAuth.registrarEstudiante(id, nom, cor, car, sem, clave);
            } else {
                System.out.print("Cargo: "); String cargo = sc.nextLine().trim();
                imprimirDependencias();
                System.out.print("ID Dependencia (DEP-01..DEP-05): "); String dep = sc.nextLine().trim();
                System.out.print("Código de autorización institucional: "); String cod = sc.nextLine().trim();
                gestorAuth.registrarPersonal(id, nom, cor, cargo, dep, clave, cod);
            }
            System.out.println("[OK] Cuenta creada exitosamente. Ya puede iniciar sesión.");
        } catch (IllegalArgumentException ex) {
            System.out.println("[Error] " + ex.getMessage());
        }
    }

    private static void menuEstudiante(Usuario est) {
        int op;
        do {
            System.out.println("\n--- [PORTAL ESTUDIANTE: " + est.getNombre() + "] ---");
            System.out.println("  1. Registrar nueva solicitud");
            System.out.println("  2. Consultar mi solicitud por ID (Tabla Hash O(1))");
            System.out.println("  3. Ver mis solicitudes (ListaSimple)");
            System.out.println("  4. Cancelar mi solicitud PENDIENTE (RN-06)");
            System.out.println("  0. Cerrar Sesión");
            System.out.print("Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> {
                    imprimirDependencias();
                    System.out.print("ID Dependencia: "); String dep = sc.nextLine().trim();
                    System.out.print("Trámite: "); String tr = sc.nextLine().trim();
                    System.out.print("Prioridad (1-3): "); int pr = leerEntero();
                    Solicitud s = gestorSolicitudes.crearSolicitud(est.getIdUsuario(), dep, tr, pr);
                    System.out.println(s != null ? "[OK] " + s : "[Error] Datos inválidos.");
                }
                case 2 -> {
                    System.out.print("ID Solicitud: ");
                    Solicitud s = gestorSolicitudes.buscarPorHash(sc.nextLine().trim());
                    if (s != null && s.getIdEstudiante().equals(est.getIdUsuario())) {
                        System.out.println(s);
                    } else {
                        System.out.println("Solicitud propia no encontrada.");
                    }
                }
                case 3 -> {
                    ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
                    for (int i = 0; i < todas.getTamano(); i++) {
                        Solicitud s = todas.obtener(i);
                        if (s.getIdEstudiante().equals(est.getIdUsuario())) System.out.println("  - " + s);
                    }
                }
                case 4 -> {
                    System.out.print("ID Solicitud a cancelar: ");
                    Solicitud s = gestorSolicitudes.buscarPorHash(sc.nextLine().trim());
                    if (s != null && s.getIdEstudiante().equals(est.getIdUsuario()) && "PENDIENTE".equals(s.getEstado())) {
                        gestorSolicitudes.actualizarEstado(s.getIdSolicitud(), "CANCELADA");
                        System.out.println("[OK] Solicitud cancelada.");
                    } else {
                        System.out.println("[Error] No se puede cancelar (inexistente, ajena o no está PENDIENTE).");
                    }
                }
                case 0 -> { /* cerrar sesion */ }
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }

    private static void menuPersonal(Usuario per) {
        int op;
        do {
            System.out.println("\n--- [PANEL PERSONAL: " + per.getNombre() + "] ---");
            System.out.println("  1. Listar todas las solicitudes (ListaSimple)");
            System.out.println("  2. Ordenar solicitudes (1=QuickSort ID | 2=Insertion Prioridad)");
            System.out.println("  3. Asignar ventanilla rotativa Round-Robin (ListaCircular)");
            System.out.println("  4. Ver historial reciente (ListaDoble)");
            System.out.println("  5. Ejecutar Pruebas Unitarias (Sem 02 + Sem 03)");
            System.out.println("  6. Ejecutar Benchmarks (1=Sem 02 | 2=Sem 03)");
            System.out.println("  0. Cerrar Sesión");
            System.out.print("Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> {
                    ArregloDinamico<Solicitud> lista = gestorSolicitudes.listarDesdeListaSimple();
                    for (int i = 0; i < lista.getTamano(); i++) System.out.println("  - " + lista.obtener(i));
                }
                case 2 -> {
                    System.out.print("Algoritmo (1=QuickSort, 2=Insertion): ");
                    int a = leerEntero();
                    if (a == 1) gestorSolicitudes.ordenarPorIdQuickSort();
                    else if (a == 2) gestorSolicitudes.ordenarPorPrioridadInsertionSort();
                    ArregloDinamico<Solicitud> lista = gestorSolicitudes.obtenerTodas();
                    for (int i = 0; i < lista.getTamano(); i++) System.out.println("  - " + lista.obtener(i));
                }
                case 3 -> {
                    System.out.print("ID Solicitud PENDIENTE: ");
                    Ventanilla v = gestorSolicitudes.asignarVentanillaRotativa(sc.nextLine().trim());
                    System.out.println(v != null ? "[OK] Asignada a " + v : "[Error] No se pudo asignar.");
                }
                case 4 -> {
                    GestorHistorial gh = gestorSolicitudes.getGestorHistorial();
                    var evs = gh.listarMasRecientesPrimero();
                    for (int i = 0; i < evs.getTamano(); i++) System.out.println("  - " + evs.obtener(i));
                }
                case 5 -> {
                    PruebasUnitariasSemana2.ejecutarTodas();
                    PruebasUnitariasSemana3.main(new String[0]);
                }
                case 6 -> {
                    System.out.print("Benchmark (1=Sem 02, 2=Sem 03): ");
                    int b = leerEntero();
                    if (b == 1) BenchmarkSemana2.ejecutarPruebasCompletas();
                    else if (b == 2) BenchmarkSemana3.ejecutarSuiteCompleta();
                }
                case 0 -> { /* cerrar sesion */ }
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }

    private static void imprimirDependencias() {
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) System.out.println("   * " + deps.obtener(i));
    }

    private static int leerEntero() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
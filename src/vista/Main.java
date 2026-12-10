package vista;

import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import java.util.Scanner;
import modelo.Dependencia;
import modelo.Estudiante;
import modelo.PersonalAtencion;
import modelo.RegistroHistorial;
import modelo.Solicitud;
import modelo.Usuario;
import modelo.Ventanilla;
import pruebas.PruebasUnitariasSemana2;
import pruebas.PruebasUnitariasSemana3;
import servicios.BenchmarkSemana2;
import servicios.BenchmarkSemana3;
import servicios.GestorHistorial;
import servicios.GestorSolicitudes;
import servicios.GestorUsuarios;
import servicios.GestorVentanillas;

/**
 * Interfaz de consola desacoplada para el Sistema Inteligente de Gestión y
 * Optimización de Servicios de Atención Universitaria (SIGAU v2.0 — Semana 03).
 *
 * <p>Integra el núcleo de la Semana 02 (ArregloFijo, ArregloDinamico, TablaHash,
 * búsquedas y ordenamientos) con las estructuras de la Semana 03 (ListaSimple,
 * ListaDoble con navegación bidireccional y ListaCircular Round-Robin).</p>
 */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final GestorUsuarios gestorUsuarios = new GestorUsuarios();
    private static final GestorSolicitudes gestorSolicitudes = new GestorSolicitudes();

    public static void main(String[] args) {
        cargarDatosIniciales();
        int opcion;
        do {
            System.out.println("\n=================================================================");
            System.out.println("  SISTEMA INTELIGENTE DE ATENCIÓN UNIVERSITARIA (SIGAU - v2.0)");
            System.out.println("  Escuela Politécnica Nacional | EDA I | Grupo 7 - Semana 03");
            System.out.println("=================================================================");
            System.out.println("  1. Ingresar como ESTUDIANTE");
            System.out.println("  2. Ingresar como PERSONAL DE ATENCIÓN");
            System.out.println("  3. Módulo de Evaluación Algorítmica (Benchmarks Sem 02 / Sem 03)");
            System.out.println("  4. Ejecutar Pruebas Unitarias y Funcionales (Sem 02 / Sem 03)");
            System.out.println("  0. Salir");
            System.out.print("Ingrese una opción: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> menuEstudiante();
                case 2 -> menuPersonal();
                case 3 -> menuBenchmarks();
                case 4 -> menuPruebas();
                case 0 -> System.out.println("Cerrando SIGAU v2.0...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    // =========================================================================
    // PERFIL ESTUDIANTE
    // =========================================================================

    private static void menuEstudiante() {
        int op;
        do {
            System.out.println("\n--- [PERFIL ESTUDIANTE — SIGAU v2.0] ---");
            System.out.println("  1. Registrar nueva solicitud");
            System.out.println("  2. Consultar estado de solicitud por ID (Tabla Hash O(1))");
            System.out.println("  3. Ver mis solicitudes registradas (Recorrido ListaSimple)");
            System.out.println("  4. Cancelar una solicitud mía (Solo PENDIENTE — RN-06)");
            System.out.println("  5. Ver catálogo de dependencias (ArregloFijo — RN-04)");
            System.out.println("  0. Volver al menú principal");
            System.out.print("Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> registrarSolicitudEstudiante();
                case 2 -> consultarSolicitudHash();
                case 3 -> verSolicitudesEstudiante();
                case 4 -> cancelarSolicitudEstudiante();
                case 5 -> imprimirDependencias();
                case 0 -> { /* volver */ }
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }

    private static void registrarSolicitudEstudiante() {
        System.out.print("ID / Cédula Estudiante: ");
        String idEst = sc.nextLine().trim();
        Usuario u = gestorUsuarios.buscarPorId(idEst);
        if (u == null) {
            System.out.println("Error: Estudiante no registrado.");
            return;
        }
        if (!(u instanceof Estudiante)) {
            System.out.println("Regla RN-01: Solo usuarios con rol ESTUDIANTE pueden registrar solicitudes.");
            return;
        }

        imprimirDependencias();
        System.out.print("ID Dependencia (ej. DEP-01): ");
        String idDep = sc.nextLine().trim();
        System.out.print("Tipo de trámite: ");
        String tramite = sc.nextLine().trim();
        System.out.print("Prioridad (1=Alta, 2=Media, 3=Normal): ");
        int prio = leerEntero();

        Solicitud s = gestorSolicitudes.crearSolicitud(idEst, idDep, tramite, prio);
        System.out.println(s != null
                ? "Registrada en TablaHash, ArregloDinamico y ListaSimple:\n  " + s
                : "Error: Verifique dependencia (DEP-01..DEP-05), trámite y prioridad (1..3).");
    }

    private static void consultarSolicitudHash() {
        System.out.print("ID Solicitud (ej. SOL-00001): ");
        String idSol = sc.nextLine().trim();
        long t0 = System.nanoTime();
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        long dtNs = System.nanoTime() - t0;

        if (s != null) {
            System.out.println("Encontrada: " + s);
        } else {
            System.out.println("Solicitud no encontrada.");
        }
        System.out.printf("Tiempo TablaHash.buscar(): %.3f µs%n", dtNs / 1000.0);
    }

    private static void verSolicitudesEstudiante() {
        System.out.print("ID / Cédula Estudiante: ");
        String idEst = sc.nextLine().trim();
        ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
        int encontradas = 0;
        for (int i = 0; i < todas.getTamano(); i++) {
            Solicitud s = todas.obtener(i);
            if (s.getIdEstudiante().equals(idEst)) {
                System.out.println("  - " + s);
                encontradas++;
            }
        }
        if (encontradas == 0) {
            System.out.println("No existen solicitudes registradas para el estudiante " + idEst + ".");
        } else {
            System.out.println("Total encontradas (ListaSimple): " + encontradas);
        }
    }

    private static void cancelarSolicitudEstudiante() {
        System.out.print("ID Solicitud a cancelar (ej. SOL-00001): ");
        String idSol = sc.nextLine().trim();
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null) {
            System.out.println("Solicitud no encontrada.");
            return;
        }
        if (!esTransicionValida(s.getEstado(), "CANCELADA")) {
            System.out.println("Regla RN-06: Solo se pueden cancelar solicitudes en estado PENDIENTE (actual: "
                    + s.getEstado() + ").");
            return;
        }
        if (gestorSolicitudes.actualizarEstado(idSol, "CANCELADA")) {
            System.out.println("Solicitud " + s.getIdSolicitud() + " cancelada y registrada en historial.");
        }
    }

    // =========================================================================
    // PERFIL PERSONAL DE ATENCIÓN
    // =========================================================================

    private static void menuPersonal() {
        int op;
        do {
            System.out.println("\n--- [PERFIL PERSONAL DE ATENCIÓN — SIGAU v2.0] ---");
            System.out.println("  1. Gestión de Usuarios (Registrar / Buscar / Correo / Eliminar / Listar)");
            System.out.println("  2. Buscar solicitud (Comparativa: Hash vs Binaria vs Lineal vs ListaSimple)");
            System.out.println("  3. Ordenar solicitudes (QuickSort por ID / Insertion Sort por Prioridad)");
            System.out.println("  4. Gestión de Solicitudes (Listar ListaSimple / Estado RN-06 / Prioridad / Eliminar)");
            System.out.println("  5. Ventanillas Rotativas — Round-Robin (ListaCircular — RF-04)");
            System.out.println("  6. Historial de Operaciones — Auditoría Bidireccional (ListaDoble)");
            System.out.println("  0. Volver al menú principal");
            System.out.print("Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> menuGestionUsuarios();
                case 2 -> buscarSolicitudComparativa();
                case 3 -> menuOrdenamiento();
                case 4 -> menuGestionSolicitudes();
                case 5 -> menuVentanillasCirculares();
                case 6 -> menuHistorialDoble();
                case 0 -> { /* volver */ }
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);
    }

    private static void menuGestionUsuarios() {
        System.out.println("\n  -- Gestión de Usuarios (TablaHash + ArregloDinamico) --");
        System.out.println("  1. Registrar Estudiante");
        System.out.println("  2. Registrar Personal de Atención");
        System.out.println("  3. Buscar usuario por ID (Hash O(1))");
        System.out.println("  4. Modificar correo de usuario");
        System.out.println("  5. Eliminar usuario");
        System.out.println("  6. Listar todos los usuarios");
        System.out.println("  0. Volver");
        System.out.print("  Opción: ");
        int op = leerEntero();

        switch (op) {
            case 1 -> {
                System.out.print("  Cédula/ID: "); String id = sc.nextLine().trim();
                System.out.print("  Nombre: "); String nom = sc.nextLine().trim();
                System.out.print("  Correo: "); String cor = sc.nextLine().trim();
                System.out.print("  Carrera: "); String car = sc.nextLine().trim();
                System.out.print("  Semestre: "); int sem = leerEntero();
                if (id.isEmpty() || nom.isEmpty() || sem <= 0) {
                    System.out.println("  Error: Datos inválidos.");
                    return;
                }
                boolean ok = gestorUsuarios.registrarUsuario(new Estudiante(id, nom, cor, car, sem));
                if (ok) {
                    gestorSolicitudes.getGestorHistorial().registrarEvento(
                            "REGISTRAR_USUARIO", id, "[ESTUDIANTE] " + nom);
                    System.out.println("  Estudiante registrado.");
                } else {
                    System.out.println("  Error: ID ya existe (RN-03).");
                }
            }
            case 2 -> {
                System.out.print("  Cédula/ID: "); String id = sc.nextLine().trim();
                System.out.print("  Nombre: "); String nom = sc.nextLine().trim();
                System.out.print("  Correo: "); String cor = sc.nextLine().trim();
                System.out.print("  Cargo: "); String cargo = sc.nextLine().trim();
                imprimirDependencias();
                System.out.print("  ID Dependencia asignada (DEP-01..DEP-05): ");
                String dep = sc.nextLine().trim().toUpperCase();
                if (gestorSolicitudes.buscarDependencia(dep) == null) {
                    System.out.println("  Error: Dependencia inválida.");
                    return;
                }
                boolean ok = gestorUsuarios.registrarUsuario(new PersonalAtencion(id, nom, cor, cargo, dep));
                if (ok) {
                    gestorSolicitudes.getGestorHistorial().registrarEvento(
                            "REGISTRAR_USUARIO", id, "[PERSONAL] " + nom + " (" + dep + ")");
                    System.out.println("  Personal registrado.");
                } else {
                    System.out.println("  Error: ID ya existe (RN-03).");
                }
            }
            case 3 -> {
                System.out.print("  ID a buscar: ");
                String id = sc.nextLine().trim();
                Usuario u = gestorUsuarios.buscarPorId(id);
                System.out.println(u != null ? "  " + u : "  No existe un usuario con ese ID.");
            }
            case 4 -> {
                System.out.print("  ID usuario: "); String id = sc.nextLine().trim();
                System.out.print("  Nuevo correo: "); String correo = sc.nextLine().trim();
                if (gestorUsuarios.modificarCorreo(id, correo)) {
                    gestorSolicitudes.getGestorHistorial().registrarEvento(
                            "MODIFICAR_CORREO", id, "Nuevo correo: " + correo);
                    System.out.println("  Correo actualizado.");
                } else {
                    System.out.println("  Usuario no encontrado.");
                }
            }
            case 5 -> {
                System.out.print("  ID usuario a eliminar: "); String id = sc.nextLine().trim();
                if (gestorUsuarios.eliminarUsuario(id)) {
                    gestorSolicitudes.getGestorHistorial().registrarEvento(
                            "ELIMINAR_USUARIO", id, "Usuario eliminado.");
                    System.out.println("  Usuario eliminado.");
                } else {
                    System.out.println("  Usuario no encontrado.");
                }
            }
            case 6 -> {
                ArregloDinamico<Usuario> todos = gestorUsuarios.obtenerTodos();
                System.out.println("  Usuarios registrados (" + todos.getTamano() + "):");
                for (int i = 0; i < todos.getTamano(); i++) {
                    System.out.println("   - " + todos.obtener(i));
                }
            }
            case 0 -> { /* volver */ }
            default -> System.out.println("  Opción no válida.");
        }
    }

    private static void buscarSolicitudComparativa() {
        System.out.print("ID Solicitud a buscar (ej. SOL-00001): ");
        String idSol = sc.nextLine().trim();

        long t0 = System.nanoTime();
        Solicitud rHash = gestorSolicitudes.buscarPorHash(idSol);
        long nsHash = System.nanoTime() - t0;

        t0 = System.nanoTime();
        Solicitud rBinaria = gestorSolicitudes.buscarBinaria(idSol);
        long nsBinaria = System.nanoTime() - t0;

        t0 = System.nanoTime();
        Solicitud rLineal = gestorSolicitudes.buscarLineal(idSol);
        long nsLineal = System.nanoTime() - t0;

        t0 = System.nanoTime();
        Solicitud rLista = gestorSolicitudes.buscarEnListaSimple(idSol);
        long nsLista = System.nanoTime() - t0;

        if (rHash != null) {
            System.out.println("Encontrada: " + rHash);
        } else {
            System.out.println("Solicitud no encontrada.");
        }
        System.out.printf("Tiempos -> Hash O(1): %.3f µs | Binaria O(log n): %.3f µs | Lineal O(n): %.3f µs | ListaSimple O(n): %.3f µs%n",
                nsHash / 1000.0, nsBinaria / 1000.0, nsLineal / 1000.0, nsLista / 1000.0);

        if (rHash != rBinaria || rBinaria != rLineal || rLineal != rLista) {
            System.out.println("[Advertencia] Se detectó inconsistencia entre las estructuras.");
        }
    }

    private static void menuOrdenamiento() {
        System.out.println("\n  -- Ordenamiento de Solicitudes --");
        System.out.println("  1. Ordenar por ID (QuickSort)");
        System.out.println("  2. Ordenar por Prioridad (Insertion Sort)");
        System.out.print("  Opción: ");
        int op = leerEntero();

        if (op == 1) {
            long t0 = System.nanoTime();
            gestorSolicitudes.ordenarPorIdQuickSort();
            long dtNs = System.nanoTime() - t0;
            imprimirSolicitudes(gestorSolicitudes.obtenerTodas());
            System.out.printf("  QuickSort completado en %.3f µs.%n", dtNs / 1000.0);
        } else if (op == 2) {
            long t0 = System.nanoTime();
            gestorSolicitudes.ordenarPorPrioridadInsertionSort();
            long dtNs = System.nanoTime() - t0;
            imprimirSolicitudes(gestorSolicitudes.obtenerTodas());
            System.out.printf("  Insertion Sort completado en %.3f µs.%n", dtNs / 1000.0);
        }
    }

    private static void menuGestionSolicitudes() {
        System.out.println("\n  -- Gestión de Solicitudes (ListaSimple + Hash + Arreglo) --");
        System.out.println("  1. Listar todas las solicitudes (Recorrido ListaSimple)");
        System.out.println("  2. Cambiar estado de una solicitud (RN-06)");
        System.out.println("  3. Modificar prioridad de una solicitud activa (1..3)");
        System.out.println("  4. Eliminar solicitud (sincronizado en las 3 estructuras)");
        System.out.println("  0. Volver");
        System.out.print("  Opción: ");
        int op = leerEntero();

        switch (op) {
            case 1 -> {
                ArregloDinamico<Solicitud> lista = gestorSolicitudes.listarDesdeListaSimple();
                System.out.println("  Solicitudes en ListaSimple (" + lista.getTamano() + "):");
                imprimirSolicitudes(lista);
            }
            case 2 -> {
                System.out.print("  ID Solicitud: ");
                String id = sc.nextLine().trim();
                Solicitud s = gestorSolicitudes.buscarPorHash(id);
                if (s == null) {
                    System.out.println("  Solicitud no encontrada.");
                    return;
                }
                System.out.println("  Estado actual: " + s.getEstado());
                System.out.print("  Nuevo estado (EN_ATENCION / FINALIZADA / CANCELADA): ");
                String destino = sc.nextLine().trim().toUpperCase();
                if (!esTransicionValida(s.getEstado(), destino)) {
                    System.out.println("  Error RN-06: Transición no permitida (" + s.getEstado() + " -> " + destino + ").");
                    return;
                }
                gestorSolicitudes.actualizarEstado(id, destino);
                System.out.println("  Estado actualizado y auditado en historial.");
            }
            case 3 -> {
                System.out.print("  ID Solicitud: ");
                String id = sc.nextLine().trim();
                Solicitud s = gestorSolicitudes.buscarPorHash(id);
                if (s == null) {
                    System.out.println("  Solicitud no encontrada.");
                    return;
                }
                if ("FINALIZADA".equals(s.getEstado()) || "CANCELADA".equals(s.getEstado())) {
                    System.out.println("  No se puede cambiar la prioridad en estado " + s.getEstado() + ".");
                    return;
                }
                System.out.print("  Nueva prioridad (1=Alta, 2=Media, 3=Normal): ");
                int p = leerEntero();
                if (gestorSolicitudes.actualizarPrioridad(id, p)) {
                    System.out.println("  Prioridad actualizada y auditada en historial.");
                } else {
                    System.out.println("  Error: Prioridad fuera de rango (1..3).");
                }
            }
            case 4 -> {
                System.out.print("  ID Solicitud a eliminar: ");
                String id = sc.nextLine().trim();
                boolean ok = gestorSolicitudes.eliminarSolicitud(id);
                System.out.println(ok
                        ? "  Eliminada de TablaHash, ArregloDinamico y ListaSimple."
                        : "  Solicitud no encontrada.");
            }
            case 0 -> { /* volver */ }
            default -> System.out.println("  Opción no válida.");
        }
    }

    private static void menuVentanillasCirculares() {
        int op;
        do {
            System.out.println("\n  -- Ventanillas Rotativas — Round-Robin (ListaCircular) --");
            System.out.println("  1. Asignar siguiente ventanilla a una solicitud PENDIENTE");
            System.out.println("  2. Ver anillo de ventanillas de una dependencia");
            System.out.println("  3. Liberar una ventanilla ocupada");
            System.out.println("  0. Volver");
            System.out.print("  Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> {
                    System.out.print("  ID Solicitud PENDIENTE (ej. SOL-00001): ");
                    String idSol = sc.nextLine().trim();
                    Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
                    if (s == null) {
                        System.out.println("  Solicitud no encontrada.");
                    } else if (!"PENDIENTE".equals(s.getEstado())) {
                        System.out.println("  Solo se asignan ventanillas a solicitudes PENDIENTE (actual: "
                                + s.getEstado() + ").");
                    } else {
                        Ventanilla v = gestorSolicitudes.asignarVentanillaRotativa(idSol);
                        System.out.println(v != null
                                ? "  [OK] Asignación Round-Robin: " + v
                                : "  Error al asignar ventanilla.");
                    }
                }
                case 2 -> {
                    imprimirDependencias();
                    System.out.print("  ID Dependencia (DEP-01..DEP-05): ");
                    String idDep = sc.nextLine().trim().toUpperCase();
                    ArregloDinamico<Ventanilla> anillo = gestorSolicitudes.getGestorVentanillas().listarVentanillas(idDep);
                    if (anillo.estaVacio()) {
                        System.out.println("  Dependencia inválida o sin ventanillas.");
                    } else {
                        System.out.println("  Anillo circular de " + idDep + " (" + anillo.getTamano() + " ventanillas):");
                        for (int i = 0; i < anillo.getTamano(); i++) {
                            System.out.println("   -> " + anillo.obtener(i));
                        }
                    }
                }
                case 3 -> {
                    System.out.print("  ID Dependencia (DEP-01..DEP-05): ");
                    String idDep = sc.nextLine().trim().toUpperCase();
                    System.out.print("  Número de ventanilla a liberar: ");
                    int num = leerEntero();
                    GestorVentanillas gv = gestorSolicitudes.getGestorVentanillas();
                    ArregloDinamico<Ventanilla> anillo = gv.listarVentanillas(idDep);
                    boolean liberada = false;
                    for (int i = 0; i < anillo.getTamano(); i++) {
                        Ventanilla v = anillo.obtener(i);
                        if (v.getNumero() == num) {
                            String previa = v.getIdSolicitudActual();
                            v.liberar();
                            gestorSolicitudes.getGestorHistorial().registrarEvento(
                                    "LIBERAR_VENTANILLA",
                                    idDep + "-V" + num,
                                    "Ventanilla liberada (atención previa: " + previa + ")");
                            System.out.println("  [OK] Ventanilla liberada: " + v);
                            liberada = true;
                            break;
                        }
                    }
                    if (!liberada) {
                        System.out.println("  Ventanilla no encontrada en " + idDep + ".");
                    }
                }
                case 0 -> { /* volver */ }
                default -> System.out.println("  Opción no válida.");
            }
        } while (op != 0);
    }

    private static void menuHistorialDoble() {
        GestorHistorial gh = gestorSolicitudes.getGestorHistorial();
        int op;
        do {
            System.out.println("\n  -- Historial de Operaciones (ListaDoble — Total: " + gh.getTotalEventos() + ") --");
            System.out.println("  1. Ver historial más reciente primero (Cola -> Cabeza)");
            System.out.println("  2. Ver historial cronológico (Cabeza -> Cola)");
            System.out.println("  3. Navegar paso a paso con cursor bidireccional (O(1))");
            System.out.println("  0. Volver");
            System.out.print("  Opción: ");
            op = leerEntero();

            switch (op) {
                case 1 -> imprimirHistorial(gh.listarMasRecientesPrimero());
                case 2 -> imprimirHistorial(gh.listarCronologico());
                case 3 -> navegarHistorialCursor(gh);
                case 0 -> { /* volver */ }
                default -> System.out.println("  Opción no válida.");
            }
        } while (op != 0);
    }

    private static void navegarHistorialCursor(GestorHistorial gh) {
        RegistroHistorial actual = gh.irMasReciente();
        if (actual == null) {
            System.out.println("  El historial está vacío.");
            return;
        }
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n  [CURSOR ACTUAL] " + actual);
            System.out.print("  Controles: [A] Anterior | [S] Siguiente | [I] Más Antiguo | [F] Más Reciente | [Q] Salir -> ");
            String cmd = sc.nextLine().trim().toUpperCase();
            switch (cmd) {
                case "A" -> {
                    RegistroHistorial prev = gh.eventoAnterior();
                    if (prev != null) actual = prev;
                    else System.out.println("  [Info] Ya estás en el evento más antiguo.");
                }
                case "S" -> {
                    RegistroHistorial next = gh.siguienteEvento();
                    if (next != null) actual = next;
                    else System.out.println("  [Info] Ya estás en el evento más reciente.");
                }
                case "I" -> actual = gh.irMasAntiguo();
                case "F" -> actual = gh.irMasReciente();
                case "Q" -> continuar = false;
                default -> System.out.println("  Comando no reconocido.");
            }
        }
    }

    // =========================================================================
    // BENCHMARKS Y PRUEBAS (SEMANAS 02 Y 03)
    // =========================================================================

    private static void menuBenchmarks() {
        System.out.println("\n--- [EVALUACIÓN ALGORÍTMICA — BENCHMARKS] ---");
        System.out.println("  1. Benchmark Semana 02 (Búsqueda Lineal/Binaria/Hash y QuickSort/InsertionSort)");
        System.out.println("  2. Benchmark Semana 03 (Listas Simple/Doble/Circular vs. ArregloDinamico)");
        System.out.println("  0. Volver");
        System.out.print("Opción: ");
        int op = leerEntero();
        if (op == 1) {
            BenchmarkSemana2.ejecutarPruebasCompletas();
        } else if (op == 2) {
            BenchmarkSemana3.ejecutarSuiteCompleta();
        }
    }

    private static void menuPruebas() {
        System.out.println("\n--- [PRUEBAS UNITARIAS Y FUNCIONALES] ---");
        System.out.println("  1. Ejecutar Pruebas Semana 02 (Arreglos, TablaHash, Consistencia)");
        System.out.println("  2. Ejecutar Pruebas Semana 03 (ListaSimple, ListaDoble, ListaCircular)");
        System.out.println("  3. Ejecutar TODAS las pruebas (Semana 02 + Semana 03)");
        System.out.println("  0. Volver");
        System.out.print("Opción: ");
        int op = leerEntero();
        if (op == 1) {
            PruebasUnitariasSemana2.ejecutarTodas();
        } else if (op == 2) {
            PruebasUnitariasSemana3.main(new String[0]);
        } else if (op == 3) {
            PruebasUnitariasSemana2.ejecutarTodas();
            PruebasUnitariasSemana3.main(new String[0]);
        }
    }

    // =========================================================================
    // UTILIDADES Y CARGA INICIAL
    // =========================================================================

    private static boolean esTransicionValida(String actual, String destino) {
        if (actual == null || destino == null) return false;
        return switch (actual) {
            case "PENDIENTE" -> "EN_ATENCION".equals(destino) || "CANCELADA".equals(destino);
            case "EN_ATENCION" -> "FINALIZADA".equals(destino);
            default -> false;
        };
    }

    private static void imprimirSolicitudes(ArregloDinamico<Solicitud> lista) {
        if (lista.estaVacio()) {
            System.out.println("  (Sin solicitudes registradas)");
            return;
        }
        for (int i = 0; i < lista.getTamano(); i++) {
            System.out.println("  " + (i + 1) + ". " + lista.obtener(i));
        }
    }

    private static void imprimirDependencias() {
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        System.out.println("  Dependencias habilitadas (ArregloFijo):");
        for (int i = 0; i < deps.getTamano(); i++) {
            System.out.println("   * " + deps.obtener(i));
        }
    }

    private static void imprimirHistorial(ArregloDinamico<RegistroHistorial> eventos) {
        if (eventos.estaVacio()) {
            System.out.println("  (Historial vacío)");
            return;
        }
        for (int i = 0; i < eventos.getTamano(); i++) {
            System.out.println("  " + (i + 1) + ". " + eventos.obtener(i));
        }
    }

    private static void cargarDatosIniciales() {
        gestorUsuarios.registrarUsuario(
                new Estudiante("1720001111", "Ana Pérez", "ana@epn.edu.ec", "Software", 4));
        gestorUsuarios.registrarUsuario(
                new PersonalAtencion("1710002222", "Carlos Méndez", "carlos.mendez@epn.edu.ec", "Analista", "DEP-02"));

        gestorSolicitudes.crearSolicitud("1720001111", "DEP-02", "Certificado de Matrícula", 2);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-01", "Préstamo de Libro", 3);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-03", "Atención Médica Urgente", 1);
    }

    private static int leerEntero() {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
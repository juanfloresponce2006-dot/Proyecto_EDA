package vista;

import estructuras.ArregloDinamico;
import java.util.Scanner;
import modelo.Estudiante;
import modelo.Solicitud;
import modelo.Usuario;
import pruebas.PruebasUnitariasSemana2;
import servicios.BenchmarkSemana2;
import servicios.GestorSolicitudes;
import servicios.GestorUsuarios;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final GestorUsuarios gestorUsuarios = new GestorUsuarios();
    private static final GestorSolicitudes gestorSolicitudes = new GestorSolicitudes();

    public static void main(String[] args) {
        cargarDatosIniciales();
        int opcion;
        do {
            System.out.println("\n=================================================================");
            System.out.println("  SISTEMA INTELIGENTE DE ATENCIÓN UNIVERSITARIA (SIGAU - v1.0)");
            System.out.println("=================================================================");
            System.out.println("  1. Ingresar como ESTUDIANTE");
            System.out.println("  2. Ingresar como PERSONAL DE ATENCIÓN");
            System.out.println("  3. Módulo de Evaluación Algorítmica (Benchmarks)");
            System.out.println("  4. Ejecutar Pruebas Unitarias y Funcionales");
            System.out.println("  0. Salir");
            System.out.print("Ingrese una opción: ");
            opcion = leerEntero();

            switch (opcion) {
                case 1 -> menuEstudiante();
                case 2 -> menuPersonal();
                case 3 -> BenchmarkSemana2.ejecutarPruebasCompletas();
                case 4 -> PruebasUnitariasSemana2.ejecutarTodas();
                case 0 -> System.out.println("Cerrando SIGAU...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    private static void menuEstudiante() {
        System.out.println("\n--- [PERFIL ESTUDIANTE] ---");
        System.out.println("1. Registrar nueva solicitud");
        System.out.println("2. Consultar estado de mi solicitud (Hash O(1))");
        System.out.print("Opción: ");
        int op = leerEntero();

        if (op == 1) {
            System.out.print("ID Estudiante: ");
            String idEst = sc.nextLine();
            if (gestorUsuarios.buscarPorId(idEst) == null) {
                System.out.println("Error: Estudiante no registrado.");
                return;
            }
            System.out.print("ID Dependencia (DEP-01 a DEP-05): ");
            String idDep = sc.nextLine();
            System.out.print("Tipo de trámite: ");
            String tramite = sc.nextLine();
            System.out.print("Prioridad (1=Alta, 2=Media, 3=Normal): ");
            int prio = leerEntero();

            Solicitud s = gestorSolicitudes.crearSolicitud(idEst, idDep, tramite, prio);
            System.out.println(s != null ? "Registrada: " + s : "Error en datos de solicitud.");
        } else if (op == 2) {
            System.out.print("ID Solicitud (ej. SOL-00001): ");
            Solicitud s = gestorSolicitudes.buscarPorHash(sc.nextLine());
            System.out.println(s != null ? s : "Solicitud no encontrada.");
        }
    }

    private static void menuPersonal() {
        System.out.println("\n--- [PERFIL PERSONAL DE ATENCIÓN] ---");
        System.out.println("1. Registrar estudiante");
        System.out.println("2. Buscar solicitud (Búsqueda Binaria)");
        System.out.println("3. Ordenar solicitudes por ID (QuickSort)");
        System.out.println("4. Ordenar solicitudes por Prioridad (Insertion Sort)");
        System.out.print("Opción: ");
        int op = leerEntero();

        switch (op) {
            case 1 -> {
                System.out.print("Cédula/ID: "); String id = sc.nextLine();
                System.out.print("Nombre: "); String nom = sc.nextLine();
                System.out.print("Correo: "); String cor = sc.nextLine();
                System.out.print("Carrera: "); String car = sc.nextLine();
                System.out.print("Semestre: "); int sem = leerEntero();
                boolean ok = gestorUsuarios.registrarUsuario(new Estudiante(id, nom, cor, car, sem));
                System.out.println(ok ? "Estudiante registrado." : "Error: ID ya existe.");
            }
            case 2 -> {
                System.out.print("ID Solicitud: ");
                Solicitud s = gestorSolicitudes.buscarBinaria(sc.nextLine());
                System.out.println(s != null ? "Encontrada: " + s : "No existe.");
            }
            case 3 -> {
                gestorSolicitudes.ordenarPorIdQuickSort();
                imprimirSolicitudes(gestorSolicitudes.obtenerTodas());
            }
            case 4 -> {
                gestorSolicitudes.ordenarPorPrioridadInsertionSort();
                imprimirSolicitudes(gestorSolicitudes.obtenerTodas());
            }
        }
    }

    private static void imprimirSolicitudes(ArregloDinamico<Solicitud> lista) {
        for (int i = 0; i < lista.getTamano(); i++) {
            System.out.println(lista.obtener(i));
        }
    }

    private static void cargarDatosIniciales() {
        gestorUsuarios.registrarUsuario(new Estudiante("1720001111", "Ana Pérez", "ana@epn.edu.ec", "Software", 4));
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
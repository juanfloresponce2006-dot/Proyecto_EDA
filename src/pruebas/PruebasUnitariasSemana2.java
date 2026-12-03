package pruebas;

import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import estructuras.TablaHash;
import modelo.Estudiante;
import modelo.Solicitud;
import servicios.GestorSolicitudes;
import servicios.GestorUsuarios;

public class PruebasUnitariasSemana2 {
    public static void ejecutarTodas() {
        System.out.println("\n=== EJECUTANDO PRUEBAS UNITARIAS Y FUNCIONALES (SEM 02) ===");
        probarArregloFijo();
        probarRedimensionamientoArregloDinamico();
        probarTablaHashYRehashing();
        probarUnicidadYConsistencia();
        System.out.println("RESULTADO: Todas las pruebas pasaron satisfactoriamente.");
    }

    private static void probarArregloFijo() {
        ArregloFijo<String> fijo = new ArregloFijo<>(2);
        assertCondicion(fijo.agregar("DEP-01"), "Debe agregar elemento 1");
        assertCondicion(fijo.agregar("DEP-02"), "Debe agregar elemento 2");
        assertCondicion(!fijo.agregar("DEP-03"), "No debe exceder capacidad fija");
        System.out.println("[OK] PU-01: ArregloFijo respeta capacidad máxima.");
    }

    private static void probarRedimensionamientoArregloDinamico() {
        ArregloDinamico<Integer> din = new ArregloDinamico<>(10);
        for (int i = 0; i < 25; i++) din.agregar(i);
        assertCondicion(din.getTamano() == 25, "Tamaño debe ser 25");
        assertCondicion(din.getCapacidad() == 40, "Capacidad debe duplicarse (10 -> 20 -> 40)");
        System.out.println("[OK] PU-02: ArregloDinamico redimensiona sin pérdida de datos.");
    }

    private static void probarTablaHashYRehashing() {
        TablaHash<String, Integer> tabla = new TablaHash<>(16);
        for (int i = 0; i < 50; i++) tabla.insertar("KEY-" + i, i);
        assertCondicion(tabla.getTamano() == 50, "Debe contener 50 claves");
        assertCondicion(tabla.getCapacidad() > 16, "Debe haber ejecutado rehashing");
        assertCondicion(tabla.buscar("KEY-49") == 49, "Debe recuperar clave tras rehash");
        System.out.println("[OK] PU-03: TablaHash resuelve colisiones y ejecuta rehashing.");
    }

    private static void probarUnicidadYConsistencia() {
        GestorUsuarios gu = new GestorUsuarios();
        Estudiante e1 = new Estudiante("1701", "Luis", "luis@epn.edu.ec", "Sistemas", 3);
        assertCondicion(gu.registrarUsuario(e1), "Primer registro debe ser exitoso");
        assertCondicion(!gu.registrarUsuario(e1), "Duplicado debe rechazarse (RN-03)");

        GestorSolicitudes gs = new GestorSolicitudes();
        Solicitud s = gs.crearSolicitud("1701", "DEP-01", "Libro", 1);
        assertCondicion(gs.buscarPorHash(s.getIdSolicitud()) != null, "Existe en Hash");
        assertCondicion(gs.buscarBinaria(s.getIdSolicitud()) != null, "Existe en ArregloDinamico");
        System.out.println("[OK] PF-01/PF-02: Unicidad RN-03 y consistencia Hash + Arreglo verificadas.");
    }

    private static void assertCondicion(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError("Fallo en prueba: " + mensaje);
    }
}
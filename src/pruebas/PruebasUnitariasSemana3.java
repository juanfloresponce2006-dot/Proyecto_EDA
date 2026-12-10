package pruebas;

import estructuras.Comparador;
import estructuras.ListaCircular;
import estructuras.ListaDoble;
import estructuras.ListaSimple;
import modelo.RegistroHistorial;
import modelo.Ventanilla;
import servicios.GestorDependencias;
import servicios.GestorHistorial;
import servicios.GestorVentanillas;

public class PruebasUnitariasSemana3 {
    private static int aprobadas = 0;
    private static int fallidas = 0;

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("     SUITE DE PRUEBAS UNITARIAS Y FUNCIONALES - SEMANA 03        ");
        System.out.println("=================================================================");

        probarListaSimple();
        probarListaDobleNavegacion();
        probarListaCircularRoundRobin();
        probarIntegracionHistorialYVentanillas();

        System.out.printf("RESUMEN SEM 03: %d aprobadas | %d fallidas%n", aprobadas, fallidas);
        if (fallidas > 0) System.exit(1);
    }

    private static void verificar(String nombre, boolean cond) {
        if (cond) { aprobadas++; System.out.println("[PASS] " + nombre); }
        else { fallidas++; System.out.println("[FAIL] " + nombre); }
    }

    private static void probarListaSimple() {
        Comparador<String> comp = String::compareTo;
        ListaSimple<String> ls = new ListaSimple<>();
        ls.insertarFinal("SOL-00001");
        ls.insertarFinal("SOL-00002");
        ls.insertarInicio("SOL-00000");

        verificar("PU-19 ListaSimple inserta inicio/final y mantiene orden",
                ls.getTamano() == 3 && "SOL-00000".equals(ls.obtener(0)) && "SOL-00002".equals(ls.obtener(2)));

        boolean mod = ls.modificar("SOL-00001", "SOL-00001-MOD", comp);
        verificar("PU-20 ListaSimple busca y modifica por comparador",
                mod && "SOL-00001-MOD".equals(ls.buscar("SOL-00001-MOD", comp)));

        boolean elim = ls.eliminar("SOL-00002", comp);
        verificar("PU-21 ListaSimple elimina cola y actualiza tamano",
                elim && ls.getTamano() == 2 && ls.buscar("SOL-00002", comp) == null);
    }

    private static void probarListaDobleNavegacion() {
        ListaDoble<String> ld = new ListaDoble<>();
        ld.insertarFinal("EV-1");
        ld.insertarFinal("EV-2");
        ld.insertarFinal("EV-3");

        boolean navOk = "EV-3".equals(ld.irAlFinal())
                && "EV-2".equals(ld.retroceder())
                && "EV-1".equals(ld.retroceder())
                && "EV-2".equals(ld.avanzar());
        verificar("PU-22 ListaDoble navega adelante y atras en O(1)", navOk);

        boolean elim = ld.eliminar("EV-2", String::compareTo);
        verificar("PU-23 ListaDoble elimina nodo intermedio preservando enlaces",
                elim && ld.getTamano() == 2 && "EV-3".equals(ld.recorrerAdelante().obtener(1)));
    }

    private static void probarListaCircularRoundRobin() {
        ListaCircular<Integer> lc = new ListaCircular<>();
        lc.insertar(1);
        lc.insertar(2);
        lc.insertar(3);

        boolean cicloOk = lc.obtenerSiguienteRotativo() == 1
                && lc.obtenerSiguienteRotativo() == 2
                && lc.obtenerSiguienteRotativo() == 3
                && lc.obtenerSiguienteRotativo() == 1;
        verificar("PU-24 ListaCircular rota ciclicamente sin reinicio de indice", cicloOk);

        boolean elim = lc.eliminar(2, Integer::compare);
        verificar("PU-25 ListaCircular elimina nodo manteniendo continuidad del anillo",
                elim && lc.getTamano() == 2);
    }

    private static void probarIntegracionHistorialYVentanillas() {
        GestorDependencias gd = new GestorDependencias();
        GestorVentanillas gv = new GestorVentanillas(gd);
        // DEP-03 (Bienestar Estudiantil) tiene 2 ventanillas
        Ventanilla v1 = gv.asignarSiguienteVentanilla("DEP-03", "SOL-00001");
        Ventanilla v2 = gv.asignarSiguienteVentanilla("DEP-03", "SOL-00002");
        Ventanilla v3 = gv.asignarSiguienteVentanilla("DEP-03", "SOL-00003");
        verificar("PF-07 Asignacion rotativa Round-Robin en DEP-03 (1 -> 2 -> 1)",
                v1.getNumero() == 1 && v2.getNumero() == 2 && v3.getNumero() == 1);

        GestorHistorial gh = new GestorHistorial();
        gh.registrarEvento("CREAR", "SOL-00001", "Alta");
        gh.registrarEvento("ASIGNAR", "SOL-00001", "Ventanilla 1");
        RegistroHistorial ultimo = gh.irMasReciente();
        RegistroHistorial previo = gh.eventoAnterior();
        verificar("PF-08 GestorHistorial permite auditar del evento mas reciente al anterior",
                "ASIGNAR".equals(ultimo.getTipoOperacion()) && "CREAR".equals(previo.getTipoOperacion()));
    }
}
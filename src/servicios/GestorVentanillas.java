package servicios;

import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import estructuras.ListaCircular;
import estructuras.TablaHash;
import modelo.Dependencia;
import modelo.Ventanilla;

/**
 * Administra las ventanillas de cada dependencia utilizando una ListaCircular por oficina,
 * garantizando asignacion rotativa equitativa (Round-Robin) en O(1).
 */
public class GestorVentanillas {
    private final TablaHash<String, ListaCircular<Ventanilla>> ventanillasPorDependencia;

    public GestorVentanillas(GestorDependencias gestorDependencias) {
        this.ventanillasPorDependencia = new TablaHash<>();
        ArregloFijo<Dependencia> deps = gestorDependencias.getDependencias();
        for (int i = 0; i < deps.getTamano(); i++) {
            Dependencia d = deps.obtener(i);
            ListaCircular<Ventanilla> anillo = new ListaCircular<>();
            for (int v = 1; v <= d.getNumeroVentanillas(); v++) {
                anillo.insertar(new Ventanilla(v, d.getIdDependencia()));
            }
            ventanillasPorDependencia.insertar(d.getIdDependencia(), anillo);
        }
    }

    /** Asigna la siguiente ventanilla disponible en orden rotativo (O(1) promedio). */
    public Ventanilla asignarSiguienteVentanilla(String idDependencia, String idSolicitud) {
        ListaCircular<Ventanilla> anillo = ventanillasPorDependencia.buscar(idDependencia.trim().toUpperCase());
        if (anillo == null || anillo.estaVacia()) {
            return null;
        }
        Ventanilla seleccionada = anillo.obtenerSiguienteRotativo();
        seleccionada.asignarSolicitud(idSolicitud);
        return seleccionada;
    }

    public ArregloDinamico<Ventanilla> listarVentanillas(String idDependencia) {
        ListaCircular<Ventanilla> anillo = ventanillasPorDependencia.buscar(idDependencia.trim().toUpperCase());
        return (anillo != null) ? anillo.recorrer() : new ArregloDinamico<>();
    }
}
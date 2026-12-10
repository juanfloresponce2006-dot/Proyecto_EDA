package servicios;

import estructuras.AlgoritmosBusquedaOrden;
import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import estructuras.Comparador;
import estructuras.ListaSimple;
import estructuras.TablaHash;
import modelo.Dependencia;
import modelo.Solicitud;
import modelo.Ventanilla;

/**
 * Servicio central de administracion de solicitudes (v2.0 - Semana 03).
 * Mantiene 100% de compatibilidad con Semana 02 (Main, VentanaSIGAU y PruebasUnitariasSemana2)
 * e integra las estructuras de la Semana 03:
 * - TablaHash<String, Solicitud>: busqueda directa O(1) por ID.
 * - ArregloDinamico<Solicitud>: ordenamientos (QuickSort / Insertion Sort) y busqueda binaria/lineal.
 * - ListaSimple<Solicitud>: gestion dinamica enlazada de solicitudes.
 * - GestorHistorial (ListaDoble): auditoria bidireccional de operaciones.
 * - GestorVentanillas (ListaCircular): asignacion rotativa (Round-Robin) de ventanillas.
 */
public class GestorSolicitudes {
    private static final Comparador<Solicitud> COMPARADOR_POR_ID =
            (a, b) -> a.getIdSolicitud().compareTo(b.getIdSolicitud());

    private final GestorDependencias gestorDependencias;
    private final TablaHash<String, Solicitud> tablaSolicitudes;
    private final ArregloDinamico<Solicitud> arregloSolicitudes;
    private final ListaSimple<Solicitud> listaEnlazadaSolicitudes;
    private final GestorHistorial gestorHistorial;
    private final GestorVentanillas gestorVentanillas;
    private int contadorSolicitudes;

    public GestorSolicitudes() {
        this(new GestorDependencias(), new GestorHistorial());
    }

    public GestorSolicitudes(GestorDependencias gestorDependencias, GestorHistorial gestorHistorial) {
        this.gestorDependencias = gestorDependencias;
        this.gestorHistorial = gestorHistorial;
        this.gestorVentanillas = new GestorVentanillas(gestorDependencias);
        this.tablaSolicitudes = new TablaHash<>(32);
        this.arregloSolicitudes = new ArregloDinamico<>(20);
        this.listaEnlazadaSolicitudes = new ListaSimple<>();
        this.contadorSolicitudes = 0;
    }

    public ArregloFijo<Dependencia> obtenerDependencias() {
        return gestorDependencias.getDependencias();
    }

    public Dependencia buscarDependencia(String idDep) {
        return gestorDependencias.buscarPorId(idDep);
    }

    /**
     * Registra una nueva solicitud validando dependencia y prioridad (1 a 3).
     * Sincroniza TablaHash, ArregloDinamico, ListaSimple y GestorHistorial.
     * Retorna null si algun parametro es invalido.
     */
    public Solicitud crearSolicitud(String idEstudiante, String idDependencia,
                                    String tipoTramite, int prioridad) {
        if (idEstudiante == null || idEstudiante.trim().isEmpty()) return null;
        if (tipoTramite == null || tipoTramite.trim().isEmpty()) return null;
        if (prioridad < 1 || prioridad > 3) return null;

        Dependencia dep = buscarDependencia(idDependencia);
        if (dep == null) return null;

        contadorSolicitudes++;
        String idSol = String.format("SOL-%05d", contadorSolicitudes);
        Solicitud nueva = new Solicitud(
                idSol,
                idEstudiante.trim(),
                dep.getIdDependencia(),
                tipoTramite.trim(),
                prioridad
        );

        tablaSolicitudes.insertar(idSol, nueva);
        arregloSolicitudes.agregar(nueva);
        listaEnlazadaSolicitudes.insertarFinal(nueva);

        gestorHistorial.registrarEvento(
                "CREAR_SOLICITUD",
                idSol,
                "Estudiante " + nueva.getIdEstudiante() + " en " + dep.getIdDependencia()
                        + " (Prioridad " + prioridad + "): " + nueva.getTipoTramite()
        );
        return nueva;
    }

    public Solicitud buscarPorHash(String idSol) {
        if (idSol == null) return null;
        return tablaSolicitudes.buscar(idSol.trim().toUpperCase());
    }

    public Solicitud buscarLineal(String idSol) {
        if (idSol == null) return null;
        return AlgoritmosBusquedaOrden.busquedaLineal(arregloSolicitudes, idSol.trim().toUpperCase());
    }

    public Solicitud buscarBinaria(String idSol) {
        if (idSol == null) return null;
        ordenarPorIdQuickSort();
        return AlgoritmosBusquedaOrden.busquedaBinaria(arregloSolicitudes, idSol.trim().toUpperCase());
    }

    public Solicitud buscarEnListaSimple(String idSol) {
        if (idSol == null) return null;
        Solicitud clave = new Solicitud(idSol.trim().toUpperCase(), "", "", "", 3);
        return listaEnlazadaSolicitudes.buscar(clave, COMPARADOR_POR_ID);
    }

    public void ordenarPorIdQuickSort() {
        if (arregloSolicitudes.getTamano() > 1) {
            AlgoritmosBusquedaOrden.quickSortPorId(arregloSolicitudes, 0, arregloSolicitudes.getTamano() - 1);
        }
    }

    public void ordenarPorPrioridadInsertionSort() {
        if (arregloSolicitudes.getTamano() > 1) {
            AlgoritmosBusquedaOrden.insertionSortPorPrioridad(arregloSolicitudes);
        }
    }

    public boolean actualizarEstado(String idSol, String nuevoEstado) {
        Solicitud s = buscarPorHash(idSol);
        if (s == null || nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            return false;
        }
        String anterior = s.getEstado();
        s.setEstado(nuevoEstado.trim().toUpperCase());
        gestorHistorial.registrarEvento(
                "CAMBIAR_ESTADO",
                s.getIdSolicitud(),
                anterior + " -> " + s.getEstado()
        );
        return true;
    }

    public boolean actualizarPrioridad(String idSol, int nuevaPrioridad) {
        if (nuevaPrioridad < 1 || nuevaPrioridad > 3) return false;
        Solicitud s = buscarPorHash(idSol);
        if (s == null) return false;
        int anterior = s.getPrioridad();
        s.setPrioridad(nuevaPrioridad);
        gestorHistorial.registrarEvento(
                "CAMBIAR_PRIORIDAD",
                s.getIdSolicitud(),
                "Prioridad " + anterior + " -> " + nuevaPrioridad
        );
        return true;
    }

    /**
     * Asigna la siguiente ventanilla de forma rotativa (ListaCircular) a una solicitud
     * y cambia su estado a EN_ATENCION.
     */
    public Ventanilla asignarVentanillaRotativa(String idSol) {
        Solicitud s = buscarPorHash(idSol);
        if (s == null) return null;

        Ventanilla asignada = gestorVentanillas.asignarSiguienteVentanilla(s.getIdDependencia(), s.getIdSolicitud());
        if (asignada == null) return null;

        s.setEstado("EN_ATENCION");
        gestorHistorial.registrarEvento(
                "ASIGNAR_VENTANILLA",
                s.getIdSolicitud(),
                "Asignada a " + asignada.getIdDependencia() + " - Ventanilla #" + asignada.getNumero()
        );
        return asignada;
    }

    /**
     * Elimina una solicitud manteniendo consistencia entre TablaHash, ArregloDinamico y ListaSimple.
     */
    public boolean eliminarSolicitud(String idSol) {
        if (idSol == null) return false;
        String idNorm = idSol.trim().toUpperCase();
        if (!tablaSolicitudes.eliminar(idNorm)) {
            return false;
        }
        for (int i = 0; i < arregloSolicitudes.getTamano(); i++) {
            if (arregloSolicitudes.obtener(i).getIdSolicitud().equals(idNorm)) {
                arregloSolicitudes.eliminar(i);
                break;
            }
        }
        Solicitud clave = new Solicitud(idNorm, "", "", "", 3);
        listaEnlazadaSolicitudes.eliminar(clave, COMPARADOR_POR_ID);

        gestorHistorial.registrarEvento(
                "ELIMINAR_SOLICITUD",
                idNorm,
                "Solicitud eliminada de TablaHash, ArregloDinamico y ListaSimple."
        );
        return true;
    }

    public ArregloDinamico<Solicitud> obtenerTodas() {
        return arregloSolicitudes;
    }

    public ArregloDinamico<Solicitud> listarDesdeListaSimple() {
        return listaEnlazadaSolicitudes.recorrer();
    }

    public ListaSimple<Solicitud> getListaEnlazadaSolicitudes() {
        return listaEnlazadaSolicitudes;
    }

    public GestorHistorial getGestorHistorial() {
        return gestorHistorial;
    }

    public GestorVentanillas getGestorVentanillas() {
        return gestorVentanillas;
    }
}
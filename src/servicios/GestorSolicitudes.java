package servicios;

import estructuras.AlgoritmosBusquedaOrden;
import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import estructuras.TablaHash;
import modelo.Dependencia;
import modelo.Solicitud;

public class GestorSolicitudes {
    private final ArregloFijo<Dependencia> dependencias;
    private final TablaHash<String, Solicitud> tablaSolicitudes;
    private final ArregloDinamico<Solicitud> arregloSolicitudes;
    private int contadorSolicitudes;

    public GestorSolicitudes() {
        this.dependencias = new ArregloFijo<>(5);
        this.tablaSolicitudes = new TablaHash<>(64);
        this.arregloSolicitudes = new ArregloDinamico<>(32);
        this.contadorSolicitudes = 0;
        inicializarDependencias();
    }

    private void inicializarDependencias() {
        dependencias.agregar(new Dependencia("DEP-01", "Biblioteca", 3));
        dependencias.agregar(new Dependencia("DEP-02", "Secretaría Académica", 4));
        dependencias.agregar(new Dependencia("DEP-03", "Bienestar Estudiantil", 2));
        dependencias.agregar(new Dependencia("DEP-04", "Laboratorios", 3));
        dependencias.agregar(new Dependencia("DEP-05", "Soporte Tecnológico", 2));
    }

    public Dependencia buscarDependencia(String idDep) {
        for (int i = 0; i < dependencias.getTamano(); i++) {
            if (dependencias.obtener(i).getIdDependencia().equalsIgnoreCase(idDep)) {
                return dependencias.obtener(i);
            }
        }
        return null;
    }

    public ArregloFijo<Dependencia> obtenerDependencias() {
        return dependencias;
    }

    public Solicitud crearSolicitud(String idEstudiante, String idDependencia, String tipoTramite, int prioridad) {
        if (buscarDependencia(idDependencia) == null || prioridad < 1 || prioridad > 3) {
            return null;
        }
        contadorSolicitudes++;
        String idSol = String.format("SOL-%05d", contadorSolicitudes);
        Solicitud nueva = new Solicitud(idSol, idEstudiante, idDependencia.toUpperCase(), tipoTramite, prioridad);
        tablaSolicitudes.insertar(idSol, nueva);
        arregloSolicitudes.agregar(nueva);
        return nueva;
    }

    public Solicitud buscarPorHash(String idSol) {
        return tablaSolicitudes.buscar(idSol);
    }

    public Solicitud buscarLineal(String idSol) {
        return AlgoritmosBusquedaOrden.busquedaLineal(arregloSolicitudes, idSol);
    }

    public Solicitud buscarBinaria(String idSol) {
        ordenarPorIdQuickSort();
        return AlgoritmosBusquedaOrden.busquedaBinaria(arregloSolicitudes, idSol);
    }

    public void ordenarPorIdQuickSort() {
        if (arregloSolicitudes.getTamano() > 1) {
            AlgoritmosBusquedaOrden.quickSortPorId(arregloSolicitudes, 0, arregloSolicitudes.getTamano() - 1);
        }
    }

    public void ordenarPorPrioridadInsertionSort() {
        AlgoritmosBusquedaOrden.insertionSortPorPrioridad(arregloSolicitudes);
    }

    public boolean actualizarEstado(String idSol, String nuevoEstado) {
        Solicitud s = tablaSolicitudes.buscar(idSol);
        if (s == null) return false;
        s.setEstado(nuevoEstado);
        return true;
    }

    public ArregloDinamico<Solicitud> obtenerTodas() {
        return arregloSolicitudes;
    }
}
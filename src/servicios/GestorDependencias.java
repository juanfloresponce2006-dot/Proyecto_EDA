package servicios;

import estructuras.ArregloFijo;
import modelo.Dependencia;

/**
 * Administra el catalogo oficial de las 5 dependencias universitarias (RN-04)
 * respaldado por un ArregloFijo de capacidad 5.
 */
public class GestorDependencias {
    public static final int TOTAL_DEPENDENCIAS = 5;
    private final ArregloFijo<Dependencia> dependencias;

    public GestorDependencias() {
        this.dependencias = new ArregloFijo<>(TOTAL_DEPENDENCIAS);
        inicializarDependencias();
    }

    private void inicializarDependencias() {
        dependencias.agregar(new Dependencia("DEP-01", "Biblioteca", 3));
        dependencias.agregar(new Dependencia("DEP-02", "Secretaría Académica", 4));
        dependencias.agregar(new Dependencia("DEP-03", "Bienestar Estudiantil", 2));
        dependencias.agregar(new Dependencia("DEP-04", "Laboratorios", 3));
        dependencias.agregar(new Dependencia("DEP-05", "Soporte Tecnológico", 2));
    }

    /** Busca una dependencia por ID. Complejidad: O(1) efectivo (k = 5). */
    public Dependencia buscarPorId(String idDependencia) {
        if (idDependencia == null) {
            return null;
        }
        String clave = idDependencia.trim();
        for (int i = 0; i < dependencias.getTamano(); i++) {
            Dependencia d = dependencias.obtener(i);
            if (d.getIdDependencia().equalsIgnoreCase(clave)) {
                return d;
            }
        }
        return null;
    }

    public boolean existe(String idDependencia) {
        return buscarPorId(idDependencia) != null;
    }

    public ArregloFijo<Dependencia> getDependencias() {
        return dependencias;
    }
}
package estructuras;

public class ArregloFijo<T> {
    private final Object[] datos;
    private int tamano;
    private final int capacidad;

    public ArregloFijo(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0.");
        }
        this.capacidad = capacidad;
        this.datos = new Object[capacidad];
        this.tamano = 0;
    }

    /** Complejidad Temporal: O(1) | Espacial: O(1) */
    public boolean agregar(T elemento) {
        if (tamano >= capacidad) {
            return false;
        }
        datos[tamano++] = elemento;
        return true;
    }

    /** Complejidad Temporal: O(1) | Espacial: O(1) */
    @SuppressWarnings("unchecked")
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        return (T) datos[indice];
    }

    /** Complejidad Temporal: O(n) | Espacial: O(1) */
    public boolean eliminar(int indice) {
        if (indice < 0 || indice >= tamano) return false;
        for (int i = indice; i < tamano - 1; i++) {
            datos[i] = datos[i + 1];
        }
        datos[--tamano] = null;
        return true;
    }

    public int getTamano() { return tamano; }
    public int getCapacidad() { return capacidad; }
    public boolean estaLleno() { return tamano == capacidad; }
}
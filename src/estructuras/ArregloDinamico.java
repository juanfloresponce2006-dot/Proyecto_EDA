package estructuras;

public class ArregloDinamico<T> {
    private Object[] datos;
    private int tamano;
    private int capacidad;

    public ArregloDinamico(int capacidadInicial) {
        this.capacidad = Math.max(10, capacidadInicial);
        this.datos = new Object[this.capacidad];
        this.tamano = 0;
    }

    /** Complejidad Temporal: O(1) amortizado, O(n) al redimensionar | Espacial: O(n) */
    public void agregar(T elemento) {
        if (tamano == capacidad) {
            redimensionar();
        }
        datos[tamano++] = elemento;
    }

    private void redimensionar() {
        capacidad *= 2;
        Object[] nuevo = new Object[capacidad];
        for (int i = 0; i < tamano; i++) {
            nuevo[i] = datos[i];
        }
        datos = nuevo;
    }

    /** Complejidad Temporal: O(1) */
    @SuppressWarnings("unchecked")
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        return (T) datos[indice];
    }

    /** Complejidad Temporal: O(1) */
    public void establecer(int indice, T elemento) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        datos[indice] = elemento;
    }

    /** Complejidad Temporal: O(n) por desplazamiento */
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
}
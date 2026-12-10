package estructuras;

public class ArregloDinamico<T> {
    private static final int CAPACIDAD_MINIMA = 10;

    private Object[] datos;
    private int tamano;
    private int capacidad;

    public ArregloDinamico() {
        this(CAPACIDAD_MINIMA);
    }

    public ArregloDinamico(int capacidadInicial) {
        this.capacidad = Math.max(CAPACIDAD_MINIMA, capacidadInicial);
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

    /**
     * Inserta un elemento en una posicion especifica desplazando los elementos posteriores.
     * Complejidad Temporal: O(n) en peor caso (indice 0), O(1) amortizado al final.
     */
    public void insertarEn(int indice, T elemento) {
        if (indice < 0 || indice > tamano) {
            throw new IndexOutOfBoundsException("Índice de inserción fuera de rango: " + indice);
        }
        if (tamano == capacidad) {
            redimensionar();
        }
        for (int i = tamano; i > indice; i--) {
            datos[i] = datos[i - 1];
        }
        datos[indice] = elemento;
        tamano++;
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

    /** Crea una copia superficial del arreglo. Complejidad: O(n). */
    @SuppressWarnings("unchecked")
    public ArregloDinamico<T> copiar() {
        ArregloDinamico<T> copia = new ArregloDinamico<>(Math.max(CAPACIDAD_MINIMA, tamano));
        for (int i = 0; i < tamano; i++) {
            copia.agregar((T) datos[i]);
        }
        return copia;
    }

    public int getTamano() { return tamano; }
    public int getCapacidad() { return capacidad; }
    public boolean estaVacio() { return tamano == 0; }
}
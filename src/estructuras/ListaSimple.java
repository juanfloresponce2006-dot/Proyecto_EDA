package estructuras;

/**
 * TAD Lista Simplemente Enlazada generica.
 * Operaciones: insercion (inicio, final), busqueda, modificacion,
 * eliminacion (inicio, final, por clave) y recorrido.
 */
public class ListaSimple<T> {

    private static class NodoSimple<T> {
        T dato;
        NodoSimple<T> siguiente;

        NodoSimple(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoSimple<T> cabeza;
    private NodoSimple<T> cola;
    private int tamano;

    public ListaSimple() {
        this.cabeza = null;
        this.cola = null;
        this.tamano = 0;
    }

    /** Complejidad Temporal: O(1) | Espacial: O(1) */
    public void insertarInicio(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (cabeza == null) {
            cabeza = cola = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        }
        tamano++;
    }

    /** Complejidad Temporal: O(1) gracias al puntero cola | Espacial: O(1) */
    public void insertarFinal(T dato) {
        NodoSimple<T> nuevo = new NodoSimple<>(dato);
        if (cabeza == null) {
            cabeza = cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamano++;
    }

    /** Complejidad Temporal: O(n) | Espacial: O(1) */
    public T obtener(int indice) {
        validarIndice(indice);
        NodoSimple<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    /** Complejidad Temporal: O(n) | Espacial: O(1) */
    public T buscar(T clave, Comparador<T> comp) {
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Complejidad Temporal: O(n) | Espacial: O(1) */
    public boolean modificar(T clave, T nuevoDato, Comparador<T> comp) {
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                actual.dato = nuevoDato;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    /** Complejidad Temporal: O(1) | Espacial: O(1) */
    public T eliminarInicio() {
        if (cabeza == null) return null;
        T dato = cabeza.dato;
        cabeza = cabeza.siguiente;
        if (cabeza == null) cola = null;
        tamano--;
        return dato;
    }

    /**
     * Elimina y retorna el ultimo elemento. Requiere recorrer hasta el penultimo nodo.
     * Complejidad Temporal: O(n) | Espacial: O(1).
     */
    public T eliminarFinal() {
        if (cabeza == null) return null;
        if (cabeza == cola) {
            T dato = cabeza.dato;
            cabeza = cola = null;
            tamano--;
            return dato;
        }
        NodoSimple<T> actual = cabeza;
        while (actual.siguiente != cola) {
            actual = actual.siguiente;
        }
        T dato = cola.dato;
        actual.siguiente = null;
        cola = actual;
        tamano--;
        return dato;
    }

    /** Complejidad Temporal: O(n) | Espacial: O(1) */
    public boolean eliminar(T clave, Comparador<T> comp) {
        if (cabeza == null) return false;

        if (comp.comparar(cabeza.dato, clave) == 0) {
            eliminarInicio();
            return true;
        }

        NodoSimple<T> anterior = cabeza;
        NodoSimple<T> actual = cabeza.siguiente;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                anterior.siguiente = actual.siguiente;
                if (actual == cola) {
                    cola = anterior;
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    /** Recorrido completo hacia ArregloDinamico para interoperar con la capa Vista. O(n) */
    public ArregloDinamico<T> recorrer() {
        ArregloDinamico<T> resultado = new ArregloDinamico<>(Math.max(10, tamano));
        NodoSimple<T> actual = cabeza;
        while (actual != null) {
            resultado.agregar(actual.dato);
            actual = actual.siguiente;
        }
        return resultado;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }
    }

    public int getTamano() { return tamano; }
    public boolean estaVacia() { return tamano == 0; }
}
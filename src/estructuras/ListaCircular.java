package estructuras;

/**
 * TAD Lista Circular generica.
 * Mantiene referencia al ultimo nodo (ultimo.siguiente es la cabeza) y un puntero
 * rotativo para asignacion equitativa (Round-Robin) en O(1).
 */
public class ListaCircular<T> {

    private static class NodoCircular<T> {
        T dato;
        NodoCircular<T> siguiente;

        NodoCircular(T dato) {
            this.dato = dato;
        }
    }

    private NodoCircular<T> ultimo;
    private NodoCircular<T> punteroRotativo;
    private int tamano;

    public ListaCircular() {
        this.ultimo = null;
        this.punteroRotativo = null;
        this.tamano = 0;
    }

    /** Inserta al final del anillo circular. Complejidad: O(1) */
    public void insertar(T dato) {
        NodoCircular<T> nuevo = new NodoCircular<>(dato);
        if (ultimo == null) {
            ultimo = nuevo;
            ultimo.siguiente = ultimo;
            punteroRotativo = ultimo;
        } else {
            nuevo.siguiente = ultimo.siguiente;
            ultimo.siguiente = nuevo;
            ultimo = nuevo;
        }
        tamano++;
    }

    /**
     * Retorna el elemento actual del puntero rotativo y avanza al siguiente en el ciclo.
     * Complejidad Temporal: O(1).
     */
    public T obtenerSiguienteRotativo() {
        if (punteroRotativo == null) return null;
        T dato = punteroRotativo.dato;
        punteroRotativo = punteroRotativo.siguiente;
        return dato;
    }

    /** Complejidad Temporal: O(n) */
    public T buscar(T clave, Comparador<T> comp) {
        if (ultimo == null) return null;
        NodoCircular<T> actual = ultimo.siguiente;
        for (int i = 0; i < tamano; i++) {
            if (comp.comparar(actual.dato, clave) == 0) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Complejidad Temporal: O(n) */
    public boolean modificar(T clave, T nuevoDato, Comparador<T> comp) {
        if (ultimo == null) return false;
        NodoCircular<T> actual = ultimo.siguiente;
        for (int i = 0; i < tamano; i++) {
            if (comp.comparar(actual.dato, clave) == 0) {
                actual.dato = nuevoDato;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    /** Complejidad Temporal: O(n) */
    public boolean eliminar(T clave, Comparador<T> comp) {
        if (ultimo == null) return false;
        NodoCircular<T> anterior = ultimo;
        NodoCircular<T> actual = ultimo.siguiente;

        for (int i = 0; i < tamano; i++) {
            if (comp.comparar(actual.dato, clave) == 0) {
                if (tamano == 1) {
                    ultimo = null;
                    punteroRotativo = null;
                } else {
                    anterior.siguiente = actual.siguiente;
                    if (actual == ultimo) {
                        ultimo = anterior;
                    }
                    if (actual == punteroRotativo) {
                        punteroRotativo = actual.siguiente;
                    }
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    /** Recorrido completo del anillo (una vuelta). Complejidad: O(n) */
    public ArregloDinamico<T> recorrer() {
        ArregloDinamico<T> res = new ArregloDinamico<>(Math.max(10, tamano));
        if (ultimo == null) return res;
        NodoCircular<T> actual = ultimo.siguiente;
        for (int i = 0; i < tamano; i++) {
            res.agregar(actual.dato);
            actual = actual.siguiente;
        }
        return res;
    }

    public int getTamano() { return tamano; }
    public boolean estaVacia() { return tamano == 0; }
}
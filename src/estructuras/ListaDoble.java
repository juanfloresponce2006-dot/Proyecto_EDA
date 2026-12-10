package estructuras;

/**
 * TAD Lista Doblemente Enlazada generica con soporte de navegacion bidireccional
 * y eliminacion en ambos extremos en O(1).
 */
public class ListaDoble<T> {

    private static class NodoDoble<T> {
        T dato;
        NodoDoble<T> anterior;
        NodoDoble<T> siguiente;

        NodoDoble(T dato) {
            this.dato = dato;
        }
    }

    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private NodoDoble<T> cursor;
    private int tamano;

    public ListaDoble() {
        this.cabeza = null;
        this.cola = null;
        this.cursor = null;
        this.tamano = 0;
    }

    /** Complejidad Temporal: O(1) */
    public void insertarInicio(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (cabeza == null) {
            cabeza = cola = cursor = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza.anterior = nuevo;
            cabeza = nuevo;
        }
        tamano++;
    }

    /** Complejidad Temporal: O(1) */
    public void insertarFinal(T dato) {
        NodoDoble<T> nuevo = new NodoDoble<>(dato);
        if (cola == null) {
            cabeza = cola = cursor = nuevo;
        } else {
            cola.siguiente = nuevo;
            nuevo.anterior = cola;
            cola = nuevo;
        }
        tamano++;
    }

    /** Complejidad Temporal: O(n) */
    public T buscar(T clave, Comparador<T> comp) {
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Complejidad Temporal: O(n) */
    public boolean modificar(T clave, T nuevoDato, Comparador<T> comp) {
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                actual.dato = nuevoDato;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    /** Elimina y retorna el primer elemento en O(1). */
    public T eliminarInicio() {
        if (cabeza == null) return null;
        T dato = cabeza.dato;
        if (cursor == cabeza) {
            cursor = cabeza.siguiente;
        }
        cabeza = cabeza.siguiente;
        if (cabeza != null) {
            cabeza.anterior = null;
        } else {
            cola = null;
        }
        tamano--;
        return dato;
    }

    /** Elimina y retorna el ultimo elemento en O(1). */
    public T eliminarFinal() {
        if (cola == null) return null;
        T dato = cola.dato;
        if (cursor == cola) {
            cursor = cola.anterior;
        }
        cola = cola.anterior;
        if (cola != null) {
            cola.siguiente = null;
        } else {
            cabeza = null;
        }
        tamano--;
        return dato;
    }

    /** Complejidad Temporal: O(n) busqueda + O(1) desenlace */
    public boolean eliminar(T clave, Comparador<T> comp) {
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            if (comp.comparar(actual.dato, clave) == 0) {
                if (actual == cursor) {
                    cursor = (actual.siguiente != null) ? actual.siguiente : actual.anterior;
                }
                if (actual.anterior != null) {
                    actual.anterior.siguiente = actual.siguiente;
                } else {
                    cabeza = actual.siguiente;
                }
                if (actual.siguiente != null) {
                    actual.siguiente.anterior = actual.anterior;
                } else {
                    cola = actual.anterior;
                }
                tamano--;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    // --- Navegacion bidireccional O(1) ---
    public T irAlInicio() {
        cursor = cabeza;
        return (cursor != null) ? cursor.dato : null;
    }

    public T irAlFinal() {
        cursor = cola;
        return (cursor != null) ? cursor.dato : null;
    }

    public T obtenerActual() {
        return (cursor != null) ? cursor.dato : null;
    }

    public T avanzar() {
        if (cursor != null && cursor.siguiente != null) {
            cursor = cursor.siguiente;
            return cursor.dato;
        }
        return null;
    }

    public T retroceder() {
        if (cursor != null && cursor.anterior != null) {
            cursor = cursor.anterior;
            return cursor.dato;
        }
        return null;
    }

    /** Recorrido de inicio a fin. O(n) */
    public ArregloDinamico<T> recorrerAdelante() {
        ArregloDinamico<T> res = new ArregloDinamico<>(Math.max(10, tamano));
        NodoDoble<T> actual = cabeza;
        while (actual != null) {
            res.agregar(actual.dato);
            actual = actual.siguiente;
        }
        return res;
    }

    /** Recorrido inverso de fin a inicio (mas reciente primero). O(n) */
    public ArregloDinamico<T> recorrerAtras() {
        ArregloDinamico<T> res = new ArregloDinamico<>(Math.max(10, tamano));
        NodoDoble<T> actual = cola;
        while (actual != null) {
            res.agregar(actual.dato);
            actual = actual.anterior;
        }
        return res;
    }

    public int getTamano() { return tamano; }
    public boolean estaVacia() { return tamano == 0; }
}
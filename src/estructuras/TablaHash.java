package estructuras;

public class TablaHash<K, V> {
    private static class EntradaHash<K, V> {
        final K clave;
        V valor;
        EntradaHash<K, V> siguiente;

        EntradaHash(K clave, V valor, EntradaHash<K, V> siguiente) {
            this.clave = clave;
            this.valor = valor;
            this.siguiente = siguiente;
        }
    }

    private EntradaHash<K, V>[] cubetas;
    private int capacidad;
    private int tamano;
    private static final double FACTOR_CARGA_MAX = 0.75;

    public TablaHash() {
        this(16);
    }

    @SuppressWarnings("unchecked")
    public TablaHash(int capacidadInicial) {
        this.capacidad = Math.max(16, capacidadInicial);
        this.cubetas = (EntradaHash<K, V>[]) new EntradaHash[this.capacidad];
        this.tamano = 0;
    }

    private int calcularIndice(K clave) {
        int hash = 0;
        String texto = clave.toString();
        for (int i = 0; i < texto.length(); i++) {
            hash = 31 * hash + texto.charAt(i);
        }
        return (hash & 0x7FFFFFFF) % capacidad;
    }

    /** Complejidad Temporal: O(1) promedio | O(n) en rehashing o colisión total */
    public void insertar(K clave, V valor) {
        if (clave == null) throw new IllegalArgumentException("La clave no puede ser nula.");

        if ((double) (tamano + 1) / capacidad > FACTOR_CARGA_MAX) {
            rehash();
        }

        int indice = calcularIndice(clave);
        EntradaHash<K, V> actual = cubetas[indice];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                actual.valor = valor; // Actualización si la clave ya existe
                return;
            }
            actual = actual.siguiente;
        }

        cubetas[indice] = new EntradaHash<>(clave, valor, cubetas[indice]);
        tamano++;
    }

    /** Complejidad Temporal: O(1) promedio | O(n) peor caso */
    public V buscar(K clave) {
        if (clave == null) return null;
        int indice = calcularIndice(clave);
        EntradaHash<K, V> actual = cubetas[indice];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                return actual.valor;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /** Complejidad Temporal: O(1) promedio | O(n) peor caso */
    public boolean eliminar(K clave) {
        if (clave == null) return false;
        int indice = calcularIndice(clave);
        EntradaHash<K, V> actual = cubetas[indice];
        EntradaHash<K, V> anterior = null;

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                if (anterior == null) {
                    cubetas[indice] = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public boolean contieneClave(K clave) {
        return buscar(clave) != null;
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        EntradaHash<K, V>[] cubetasAntiguas = cubetas;
        capacidad *= 2;
        cubetas = (EntradaHash<K, V>[]) new EntradaHash[capacidad];
        tamano = 0;

        for (EntradaHash<K, V> nodo : cubetasAntiguas) {
            while (nodo != null) {
                insertar(nodo.clave, nodo.valor);
                nodo = nodo.siguiente;
            }
        }
    }

    public int getTamano() { return tamano; }
    public int getCapacidad() { return capacidad; }
}
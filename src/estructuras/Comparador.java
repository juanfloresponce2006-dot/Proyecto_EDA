package estructuras;

/**
 * Interfaz funcional propia para comparar elementos sin acoplar las estructuras
 * de datos genericas al modelo de dominio ni a colecciones nativas del lenguaje.
 */
@FunctionalInterface
public interface Comparador<T> {
    /**
     * Compara dos elementos.
     *
     * @return valor negativo si a < b, 0 si a == b, valor positivo si a > b.
     */
    int comparar(T a, T b);
}
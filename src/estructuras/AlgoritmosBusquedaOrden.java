package estructuras;

import modelo.Solicitud;

public class AlgoritmosBusquedaOrden {

    /** Búsqueda Lineal: Mejor Ω(1), Promedio Θ(n), Peor O(n) | Espacio O(1) */
    public static Solicitud busquedaLineal(ArregloDinamico<Solicitud> arreglo, String idBuscado) {
        for (int i = 0; i < arreglo.getTamano(); i++) {
            if (arreglo.obtener(i).getIdSolicitud().equals(idBuscado)) {
                return arreglo.obtener(i);
            }
        }
        return null;
    }

    /** Búsqueda Binaria (arreglo ordenado por ID): Ω(1), Θ(log n), O(log n) | Espacio O(1) */
    public static Solicitud busquedaBinaria(ArregloDinamico<Solicitud> arreglo, String idBuscado) {
        int inicio = 0;
        int fin = arreglo.getTamano() - 1;

        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            String idActual = arreglo.obtener(medio).getIdSolicitud();
            int cmp = idActual.compareTo(idBuscado);

            if (cmp == 0) return arreglo.obtener(medio);
            if (cmp < 0) inicio = medio + 1;
            else fin = medio - 1;
        }
        return null;
    }

    /** QuickSort por ID (pivote en punto medio para evitar O(n^2) en datos ordenados) */
    public static void quickSortPorId(ArregloDinamico<Solicitud> arreglo, int bajo, int alto) {
        if (bajo < alto) {
            int p = particionar(arreglo, bajo, alto);
            quickSortPorId(arreglo, bajo, p - 1);
            quickSortPorId(arreglo, p + 1, alto);
        }
    }

    private static int particionar(ArregloDinamico<Solicitud> arreglo, int bajo, int alto) {
        int medio = bajo + (alto - bajo) / 2;
        intercambiar(arreglo, medio, alto);

        String pivote = arreglo.obtener(alto).getIdSolicitud();
        int i = bajo - 1;
        for (int j = bajo; j < alto; j++) {
            if (arreglo.obtener(j).getIdSolicitud().compareTo(pivote) <= 0) {
                i++;
                intercambiar(arreglo, i, j);
            }
        }
        intercambiar(arreglo, i + 1, alto);
        return i + 1;
    }

    /** Insertion Sort por Prioridad (1: Alta, 2: Media, 3: Normal): Ω(n), Θ(n^2), O(n^2) | Espacio O(1) */
    public static void insertionSortPorPrioridad(ArregloDinamico<Solicitud> arreglo) {
        for (int i = 1; i < arreglo.getTamano(); i++) {
            Solicitud actual = arreglo.obtener(i);
            int j = i - 1;
            while (j >= 0 && arreglo.obtener(j).getPrioridad() > actual.getPrioridad()) {
                arreglo.establecer(j + 1, arreglo.obtener(j));
                j--;
            }
            arreglo.establecer(j + 1, actual);
        }
    }

    private static void intercambiar(ArregloDinamico<Solicitud> arreglo, int i, int j) {
        Solicitud temp = arreglo.obtener(i);
        arreglo.establecer(i, arreglo.obtener(j));
        arreglo.establecer(j, temp);
    }
}
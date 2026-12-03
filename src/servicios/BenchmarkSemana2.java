package servicios;

import estructuras.AlgoritmosBusquedaOrden;
import estructuras.ArregloDinamico;
import estructuras.TablaHash;
import java.util.Random;
import modelo.Solicitud;

public class BenchmarkSemana2 {
    private static final int[] VOLUMENES = {100, 1000, 10000, 50000};
    private static final int REPETICIONES = 10;

    public static void ejecutarPruebasCompletas() {
        System.out.println("\n================ BENCHMARK DE EFICIENCIA (SEMANA 02) ================");
        System.out.printf("%-10s | %-12s | %-12s | %-12s | %-12s | %-14s%n",
                "N", "Lineal(ms)", "Binaria(ms)", "Hash(ms)", "Quick(ms)", "Insertion(ms)");
        System.out.println("---------------------------------------------------------------------");

        Random rnd = new Random(42);
        for (int n : VOLUMENES) {
            ArregloDinamico<Solicitud> baseOrdenada = new ArregloDinamico<>(n);
            TablaHash<String, Solicitud> hash = new TablaHash<>(n * 2);

            for (int i = 1; i <= n; i++) {
                String id = String.format("SOL-%05d", i);
                Solicitud s = new Solicitud(id, "EST-" + i, "DEP-01", "Trámite", rnd.nextInt(3) + 1);
                baseOrdenada.agregar(s);
                hash.insertar(id, s);
            }

            String idPeorCaso = String.format("SOL-%05d", n);

            double tLineal = medirPromedio(() -> AlgoritmosBusquedaOrden.busquedaLineal(baseOrdenada, idPeorCaso));
            double tBinaria = medirPromedio(() -> AlgoritmosBusquedaOrden.busquedaBinaria(baseOrdenada, idPeorCaso));
            double tHash = medirPromedio(() -> hash.buscar(idPeorCaso));

            double tQuick = medirPromedio(() -> {
                ArregloDinamico<Solicitud> copia = generarDesordenado(n, rnd);
                AlgoritmosBusquedaOrden.quickSortPorId(copia, 0, copia.getTamano() - 1);
            });

            double tInsertion = medirPromedio(() -> {
                ArregloDinamico<Solicitud> copia = generarDesordenado(n, rnd);
                AlgoritmosBusquedaOrden.insertionSortPorPrioridad(copia);
            });

            System.out.printf("%-10d | %-12.4f | %-12.4f | %-12.4f | %-12.4f | %-14.4f%n",
                    n, tLineal, tBinaria, tHash, tQuick, tInsertion);
        }
    }

    private static ArregloDinamico<Solicitud> generarDesordenado(int n, Random rnd) {
        ArregloDinamico<Solicitud> arr = new ArregloDinamico<>(n);
        for (int i = 0; i < n; i++) {
            String id = String.format("SOL-%05d", rnd.nextInt(n * 10));
            arr.agregar(new Solicitud(id, "EST-" + i, "DEP-02", "Certificado", rnd.nextInt(3) + 1));
        }
        return arr;
    }

    private static double medirPromedio(Runnable tarea) {
        long totalNano = 0;
        for (int i = 0; i < REPETICIONES; i++) {
            long inicio = System.nanoTime();
            tarea.run();
            totalNano += (System.nanoTime() - inicio);
        }
        return (totalNano / (double) REPETICIONES) / 1_000_000.0;
    }
}
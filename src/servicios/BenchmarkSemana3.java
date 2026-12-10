package servicios;

import estructuras.ArregloDinamico;
import estructuras.Comparador;
import estructuras.ListaCircular;
import estructuras.ListaDoble;
import estructuras.ListaSimple;
import modelo.Solicitud;

/**
 * Motor empirico de pruebas de eficiencia para Semana 03 (RF-09).
 * Compara ArregloDinamico vs. ListaSimple, ListaDoble y ListaCircular en:
 * - Insercion al final e insercion al inicio
 * - Busqueda en peor caso (O(n))
 * - Eliminacion al inicio y al final (ListaDoble O(1) vs ListaSimple O(n) al final)
 * - Rotacion Round-Robin en ListaCircular (O(1))
 */
public class BenchmarkSemana3 {
    private static final int[] VOLUMENES = {100, 1000, 10000, 50000};
    private static final int REPS_BUSQUEDA = 10;
    private static final Comparador<Solicitud> COMPARADOR_POR_ID =
            (a, b) -> a.getIdSolicitud().compareTo(b.getIdSolicitud());

    public static void main(String[] args) {
        ejecutarSuiteCompleta();
    }

    public static void ejecutarSuiteCompleta() {
        System.out.println("=====================================================================================================");
        System.out.println("             BENCHMARK EMPIRICO SEMANA 03 - LISTAS ENLAZADAS vs. ARREGLO DINAMICO (ms)               ");
        System.out.println("=====================================================================================================");
        ejecutarWarmUp();

        System.out.println();
        System.out.println("[1] INSERCION AL FINAL (N elementos) E INSERCION AL INICIO (N elementos)");
        System.out.printf("%-8s | %-13s | %-13s | %-13s | %-13s | %-13s | %-13s%n",
                "N", "InsFin Arr", "InsFin Simp", "InsFin Dobl", "InsIni Arr*", "InsIni Simp", "InsIni Dobl");
        System.out.println("-----------------------------------------------------------------------------------------------------");

        StringBuilder tablaBusqElim = new StringBuilder();

        for (int n : VOLUMENES) {
            ArregloDinamico<Solicitud> lote = generarLote(n);

            // Insercion al final
            long t0 = System.nanoTime();
            ArregloDinamico<Solicitud> arrFin = new ArregloDinamico<>();
            for (int i = 0; i < n; i++) {
                arrFin.agregar(lote.obtener(i));
            }
            double msFinArr = (System.nanoTime() - t0) / 1_000_000.0;

            t0 = System.nanoTime();
            ListaSimple<Solicitud> lsFin = new ListaSimple<>();
            for (int i = 0; i < n; i++) {
                lsFin.insertarFinal(lote.obtener(i));
            }
            double msFinSimp = (System.nanoTime() - t0) / 1_000_000.0;

            t0 = System.nanoTime();
            ListaDoble<Solicitud> ldFin = new ListaDoble<>();
            for (int i = 0; i < n; i++) {
                ldFin.insertarFinal(lote.obtener(i));
            }
            double msFinDobl = (System.nanoTime() - t0) / 1_000_000.0;

            // Insercion al inicio (O(n^2) acumulado en arreglo; tope de 20k en N=50000 para no bloquear)
            t0 = System.nanoTime();
            ArregloDinamico<Solicitud> arrIni = new ArregloDinamico<>();
            int limiteArrIni = Math.min(n, 20000);
            for (int i = 0; i < limiteArrIni; i++) {
                arrIni.insertarEn(0, lote.obtener(i));
            }
            double msIniArr = (System.nanoTime() - t0) / 1_000_000.0;
            String strIniArr = (limiteArrIni < n)
                    ? String.format("%.2f (20k)", msIniArr)
                    : String.format("%.4f", msIniArr);

            t0 = System.nanoTime();
            ListaSimple<Solicitud> lsIni = new ListaSimple<>();
            for (int i = 0; i < n; i++) {
                lsIni.insertarInicio(lote.obtener(i));
            }
            double msIniSimp = (System.nanoTime() - t0) / 1_000_000.0;

            t0 = System.nanoTime();
            ListaDoble<Solicitud> ldIni = new ListaDoble<>();
            for (int i = 0; i < n; i++) {
                ldIni.insertarInicio(lote.obtener(i));
            }
            double msIniDobl = (System.nanoTime() - t0) / 1_000_000.0;

            System.out.printf("%-8d | %13.4f | %13.4f | %13.4f | %13s | %13.4f | %13.4f%n",
                    n, msFinArr, msFinSimp, msFinDobl, strIniArr, msIniSimp, msIniDobl);

            // Busqueda peor caso (ultimo elemento)
            Solicitud objetivo = lote.obtener(n - 1);
            double msBusqSimp = medirBusquedaSimple(lsFin, objetivo);
            double msBusqDobl = medirBusquedaDoble(ldFin, objetivo);

            // Eliminacion al final (1 operacion): ListaSimple O(n) vs ListaDoble O(1)
            t0 = System.nanoTime();
            lsFin.eliminarFinal();
            double msElimFinSimp = (System.nanoTime() - t0) / 1_000_000.0;

            t0 = System.nanoTime();
            ldFin.eliminarFinal();
            double msElimFinDobl = (System.nanoTime() - t0) / 1_000_000.0;

            // Eliminacion al inicio (1 operacion): ArregloDinamico O(n) vs ListaSimple O(1)
            t0 = System.nanoTime();
            arrFin.eliminar(0);
            double msElimIniArr = (System.nanoTime() - t0) / 1_000_000.0;

            t0 = System.nanoTime();
            lsIni.eliminarInicio();
            double msElimIniSimp = (System.nanoTime() - t0) / 1_000_000.0;

            tablaBusqElim.append(String.format(
                    "%-8d | %13.4f | %13.4f | %13.5f | %13.5f | %13.5f | %13.5f%n",
                    n, msBusqSimp, msBusqDobl, msElimFinSimp, msElimFinDobl, msElimIniArr, msElimIniSimp
            ));
        }

        System.out.println();
        System.out.println("[2] BUSQUEDA PEOR CASO Y ELIMINACION EN EXTREMOS (1 operacion en estructura de tamano N, en ms)");
        System.out.printf("%-8s | %-13s | %-13s | %-13s | %-13s | %-13s | %-13s%n",
                "N", "Busq Simp", "Busq Dobl", "ElimFin Simp", "ElimFin Dobl", "ElimIni Arr", "ElimIni Simp");
        System.out.println("-----------------------------------------------------------------------------------------------------");
        System.out.print(tablaBusqElim.toString());

        // Prueba ListaCircular: 100,000 asignaciones rotativas sobre 10 ventanillas
        ListaCircular<String> anillo = new ListaCircular<>();
        for (int i = 1; i <= 10; i++) {
            anillo.insertar("VENT-" + i);
        }
        long t0 = System.nanoTime();
        String ultima = null;
        for (int i = 0; i < 100_000; i++) {
            ultima = anillo.obtenerSiguienteRotativo();
        }
        double msCircular = (System.nanoTime() - t0) / 1_000_000.0;
        System.out.printf("%n[3] ListaCircular (Round-Robin): 100,000 rotaciones en %.4f ms (ultima: %s) -> O(1) constante%n",
                msCircular, ultima);
        System.out.println("=====================================================================================================");
    }

    private static void ejecutarWarmUp() {
        ListaSimple<Integer> ls = new ListaSimple<>();
        ListaDoble<Integer> ld = new ListaDoble<>();
        for (int i = 0; i < 1000; i++) {
            ls.insertarFinal(i);
            ld.insertarFinal(i);
        }
        ls.recorrer();
        ld.recorrerAtras();
    }

    private static ArregloDinamico<Solicitud> generarLote(int n) {
        ArregloDinamico<Solicitud> lote = new ArregloDinamico<>(n);
        for (int i = 1; i <= n; i++) {
            lote.agregar(new Solicitud(
                    String.format("SOL-%05d", i),
                    String.format("1720%06d", i),
                    "DEP-01",
                    "Tramite-" + i,
                    (i % 3) + 1
            ));
        }
        return lote;
    }

    private static double medirBusquedaSimple(ListaSimple<Solicitud> lista, Solicitud obj) {
        long t = 0;
        for (int r = 0; r < REPS_BUSQUEDA; r++) {
            long inicio = System.nanoTime();
            lista.buscar(obj, COMPARADOR_POR_ID);
            t += (System.nanoTime() - inicio);
        }
        return (t / (double) REPS_BUSQUEDA) / 1_000_000.0;
    }

    private static double medirBusquedaDoble(ListaDoble<Solicitud> lista, Solicitud obj) {
        long t = 0;
        for (int r = 0; r < REPS_BUSQUEDA; r++) {
            long inicio = System.nanoTime();
            lista.buscar(obj, COMPARADOR_POR_ID);
            t += (System.nanoTime() - inicio);
        }
        return (t / (double) REPS_BUSQUEDA) / 1_000_000.0;
    }
}
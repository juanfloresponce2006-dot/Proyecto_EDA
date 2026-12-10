package servicios;

import estructuras.ArregloDinamico;
import estructuras.ListaDoble;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import modelo.RegistroHistorial;

/**
 * Administra el historial de operaciones mediante ListaDoble,
 * permitiendo consultar eventos recientes y navegar adelante/atras en O(1).
 */
public class GestorHistorial {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ListaDoble<RegistroHistorial> historial;
    private long secuencia;

    public GestorHistorial() {
        this.historial = new ListaDoble<>();
        this.secuencia = 0;
    }

    public RegistroHistorial registrarEvento(String tipoOperacion, String idEntidad, String detalle) {
        secuencia++;
        String id = String.format("HIS-%05d", secuencia);
        RegistroHistorial reg = new RegistroHistorial(
                id, tipoOperacion, idEntidad, detalle, LocalDateTime.now().format(FMT)
        );
        historial.insertarFinal(reg);
        return reg;
    }

    public RegistroHistorial irMasReciente() { return historial.irAlFinal(); }
    public RegistroHistorial irMasAntiguo() { return historial.irAlInicio(); }
    public RegistroHistorial siguienteEvento() { return historial.avanzar(); }
    public RegistroHistorial eventoAnterior() { return historial.retroceder(); }
    public ArregloDinamico<RegistroHistorial> listarCronologico() { return historial.recorrerAdelante(); }
    public ArregloDinamico<RegistroHistorial> listarMasRecientesPrimero() { return historial.recorrerAtras(); }
    public int getTotalEventos() { return historial.getTamano(); }
}
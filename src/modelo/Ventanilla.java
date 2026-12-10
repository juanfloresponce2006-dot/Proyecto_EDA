package modelo;

/**
 * Modela una ventanilla de atencion perteneciente a una dependencia.
 * Se gestiona mediante ListaCircular para asignacion rotativa (Round-Robin).
 */
public class Ventanilla {
    private final int numero;
    private final String idDependencia;
    private String estado; // LIBRE, OCUPADA
    private String idSolicitudActual;
    private int totalAtendidas;

    public Ventanilla(int numero, String idDependencia) {
        this.numero = numero;
        this.idDependencia = idDependencia;
        this.estado = "LIBRE";
        this.idSolicitudActual = "-";
        this.totalAtendidas = 0;
    }

    public void asignarSolicitud(String idSolicitud) {
        this.idSolicitudActual = idSolicitud;
        this.estado = "OCUPADA";
        this.totalAtendidas++;
    }

    public void liberar() {
        this.idSolicitudActual = "-";
        this.estado = "LIBRE";
    }

    public int getNumero() { return numero; }
    public String getIdDependencia() { return idDependencia; }
    public String getEstado() { return estado; }
    public String getIdSolicitudActual() { return idSolicitudActual; }
    public int getTotalAtendidas() { return totalAtendidas; }

    @Override
    public String toString() {
        return idDependencia + " - Ventanilla #" + numero
                + " | Estado: " + estado + " | Actual: " + idSolicitudActual
                + " | Atendidas: " + totalAtendidas;
    }
}
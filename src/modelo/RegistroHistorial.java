package modelo;

/**
 * Representa un evento auditable dentro del sistema SIGAU.
 * Se almacena en ListaDoble para permitir navegacion cronologica adelante y atras.
 */
public class RegistroHistorial {
    private final String idRegistro;
    private final String tipoOperacion;
    private final String idEntidad;
    private String detalle;
    private final String fechaHora;

    public RegistroHistorial(String idRegistro, String tipoOperacion,
                             String idEntidad, String detalle, String fechaHora) {
        this.idRegistro = idRegistro;
        this.tipoOperacion = tipoOperacion;
        this.idEntidad = idEntidad;
        this.detalle = detalle;
        this.fechaHora = fechaHora;
    }

    public String getIdRegistro() { return idRegistro; }
    public String getTipoOperacion() { return tipoOperacion; }
    public String getIdEntidad() { return idEntidad; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public String getFechaHora() { return fechaHora; }

    @Override
    public String toString() {
        return idRegistro + " | " + fechaHora + " | [" + tipoOperacion + "] "
                + idEntidad + " -> " + detalle;
    }
}
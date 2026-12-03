package modelo;

public class Solicitud implements Comparable<Solicitud> {
    private final String idSolicitud;
    private final String idEstudiante;
    private final String idDependencia;
    private String tipoTramite;
    private int prioridad; // 1: Alta, 2: Media, 3: Normal
    private String estado; // PENDIENTE, EN_ATENCION, FINALIZADA, CANCELADA
    private final long fechaRegistro;

    public Solicitud(String idSolicitud, String idEstudiante, String idDependencia,
                     String tipoTramite, int prioridad) {
        this.idSolicitud = idSolicitud;
        this.idEstudiante = idEstudiante;
        this.idDependencia = idDependencia;
        this.tipoTramite = tipoTramite;
        this.prioridad = prioridad;
        this.estado = "PENDIENTE";
        this.fechaRegistro = System.currentTimeMillis();
    }

    public String getIdSolicitud() { return idSolicitud; }
    public String getIdEstudiante() { return idEstudiante; }
    public String getIdDependencia() { return idDependencia; }
    public String getTipoTramite() { return tipoTramite; }
    public void setTipoTramite(String tipoTramite) { this.tipoTramite = tipoTramite; }
    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public long getFechaRegistro() { return fechaRegistro; }

    @Override
    public int compareTo(Solicitud otra) {
        return this.idSolicitud.compareTo(otra.idSolicitud);
    }

    @Override
    public String toString() {
        return idSolicitud + " | Est: " + idEstudiante + " | Dep: " + idDependencia
                + " | Trámite: " + tipoTramite + " | Prioridad: " + prioridad
                + " | Estado: " + estado;
    }
}
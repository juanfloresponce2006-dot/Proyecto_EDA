package modelo;

public class PersonalAtencion extends Usuario {
    private String cargo;
    private String idDependenciaAsignada;

    public PersonalAtencion(String idUsuario, String nombre, String correo,
                            String cargo, String idDependenciaAsignada) {
        this(idUsuario, nombre, correo, cargo, idDependenciaAsignada, "");
    }

    public PersonalAtencion(String idUsuario, String nombre, String correo,
                            String cargo, String idDependenciaAsignada, String contrasenaHash) {
        super(idUsuario, nombre, correo, "PERSONAL", contrasenaHash);
        this.cargo = cargo;
        this.idDependenciaAsignada = idDependenciaAsignada;
    }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public String getIdDependenciaAsignada() { return idDependenciaAsignada; }
    public void setIdDependenciaAsignada(String idDependenciaAsignada) {
        this.idDependenciaAsignada = idDependenciaAsignada;
    }

    @Override
    public String toString() {
        return super.toString() + " | Cargo: " + cargo + " | Dependencia: " + idDependenciaAsignada;
    }
}
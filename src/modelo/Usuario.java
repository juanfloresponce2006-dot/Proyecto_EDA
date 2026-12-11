package modelo;

public abstract class Usuario {
    private final String idUsuario;
    private String nombre;
    private String correo;
    private final String rol;
    private String contrasenaHash;

    public Usuario(String idUsuario, String nombre, String correo, String rol) {
        this(idUsuario, nombre, correo, rol, "");
    }

    public Usuario(String idUsuario, String nombre, String correo, String rol, String contrasenaHash) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.contrasenaHash = (contrasenaHash == null) ? "" : contrasenaHash;
    }

    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getRol() { return rol; }
    public String getContrasenaHash() { return contrasenaHash; }
    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = (contrasenaHash == null) ? "" : contrasenaHash;
    }

    @Override
    public String toString() {
        return "[" + rol + "] ID: " + idUsuario + " | Nombre: " + nombre + " | Correo: " + correo;
    }
}
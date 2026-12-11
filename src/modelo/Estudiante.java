package modelo;

public class Estudiante extends Usuario {
    private String carrera;
    private int semestre;

    public Estudiante(String idUsuario, String nombre, String correo, String carrera, int semestre) {
        this(idUsuario, nombre, correo, carrera, semestre, "");
    }

    public Estudiante(String idUsuario, String nombre, String correo,
                      String carrera, int semestre, String contrasenaHash) {
        super(idUsuario, nombre, correo, "ESTUDIANTE", contrasenaHash);
        this.carrera = carrera;
        this.semestre = semestre;
    }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }
    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    @Override
    public String toString() {
        return super.toString() + " | Carrera: " + carrera + " | Semestre: " + semestre;
    }
}
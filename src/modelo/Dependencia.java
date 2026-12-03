package modelo;

public class Dependencia {
    private final String idDependencia;
    private final String nombre;
    private final int numeroVentanillas;

    public Dependencia(String idDependencia, String nombre, int numeroVentanillas) {
        this.idDependencia = idDependencia;
        this.nombre = nombre;
        this.numeroVentanillas = numeroVentanillas;
    }

    public String getIdDependencia() { return idDependencia; }
    public String getNombre() { return nombre; }
    public int getNumeroVentanillas() { return numeroVentanillas; }

    @Override
    public String toString() {
        return idDependencia + " - " + nombre + " (" + numeroVentanillas + " ventanillas)";
    }
}
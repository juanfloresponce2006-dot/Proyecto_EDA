package servicios;

import modelo.Estudiante;
import modelo.PersonalAtencion;

/**
 * Contenedor compartido de servicios en memoria para toda la sesion de ejecucion.
 * Permite cambiar de usuario (Login -> SIGAU -> Logout -> Login) sin perder los datos creados.
 */
public class ContextoSIGAU {
    private final GestorUsuarios gestorUsuarios;
    private final GestorSolicitudes gestorSolicitudes;
    private final GestorAutenticacion gestorAutenticacion;

    public ContextoSIGAU() {
        this.gestorUsuarios = new GestorUsuarios();
        this.gestorSolicitudes = new GestorSolicitudes();
        this.gestorAutenticacion = new GestorAutenticacion(
                gestorUsuarios,
                gestorSolicitudes.getGestorHistorial()
        );
        cargarDatosIniciales();
    }

    private void cargarDatosIniciales() {
        gestorUsuarios.registrarUsuario(new Estudiante(
                "1720001111", "Ana Pérez", "ana@epn.edu.ec", "Software", 4,
                GestorAutenticacion.hashContrasena("est123")));

        gestorUsuarios.registrarUsuario(new PersonalAtencion(
                "1710002222", "Carlos Méndez", "carlos.mendez@epn.edu.ec", "Analista", "DEP-02",
                GestorAutenticacion.hashContrasena("adm123")));

        gestorSolicitudes.crearSolicitud("1720001111", "DEP-02", "Certificado de Matrícula", 2);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-01", "Préstamo de Libro", 3);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-03", "Atención Médica Urgente", 1);
    }

    public GestorUsuarios getGestorUsuarios() { return gestorUsuarios; }
    public GestorSolicitudes getGestorSolicitudes() { return gestorSolicitudes; }
    public GestorAutenticacion getGestorAutenticacion() { return gestorAutenticacion; }
}
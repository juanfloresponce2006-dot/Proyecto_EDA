package servicios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import modelo.Estudiante;
import modelo.PersonalAtencion;
import modelo.Usuario;

/**
 * Servicio de autenticacion, registro (Sign Up) y control de sesion (RBAC).
 * Valida credenciales en O(1) promedio apoyandose en la TablaHash de GestorUsuarios
 * y registra auditoria de accesos en GestorHistorial (ListaDoble).
 */
public class GestorAutenticacion {
    public static final String CODIGO_AUTORIZACION_PERSONAL = "EPN-PERSONAL-2026";
    public static final int LONGITUD_MINIMA_CLAVE = 4;

    private final GestorUsuarios gestorUsuarios;
    private final GestorHistorial gestorHistorial;
    private Usuario usuarioActual;

    public GestorAutenticacion(GestorUsuarios gestorUsuarios, GestorHistorial gestorHistorial) {
        this.gestorUsuarios = gestorUsuarios;
        this.gestorHistorial = gestorHistorial;
        this.usuarioActual = null;
    }

    /**
     * Genera el resumen criptografico SHA-256 en formato hexadecimal para una contrasena.
     */
    public static String hashContrasena(String textoPlano) {
        if (textoPlano == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(textoPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 no disponible en la JVM.", e);
        }
    }

    /**
     * Autentica un usuario por ID/Cedula o Correo institucional.
     * @return el Usuario autenticado o null si las credenciales son invalidas.
     */
    public Usuario iniciarSesion(String identificador, String contrasenaPlano) {
        if (identificador == null || identificador.trim().isEmpty()
                || contrasenaPlano == null || contrasenaPlano.isEmpty()) {
            return null;
        }

        Usuario u = gestorUsuarios.buscarPorIdentificador(identificador.trim());
        String hashIngresado = hashContrasena(contrasenaPlano);

        if (u == null || !hashIngresado.equals(u.getContrasenaHash())) {
            gestorHistorial.registrarEvento(
                    "LOGIN_FALLIDO",
                    identificador.trim(),
                    "Intento de acceso con credenciales incorrectas.");
            return null;
        }

        this.usuarioActual = u;
        gestorHistorial.registrarEvento(
                "LOGIN_EXITOSO",
                u.getIdUsuario(),
                "Inicio de sesion como " + u.getRol() + " (" + u.getNombre() + ").");
        return u;
    }

    /**
     * Registra un nuevo Estudiante desde la pantalla de Sign Up.
     * Lanza IllegalArgumentException con el motivo exacto si alguna validacion falla.
     */
    public Estudiante registrarEstudiante(String id, String nombre, String correo,
                                          String carrera, int semestre, String contrasenaPlano) {
        validarDatosComunes(id, nombre, correo, contrasenaPlano);
        if (carrera == null || carrera.trim().isEmpty()) {
            throw new IllegalArgumentException("La carrera es obligatoria.");
        }
        if (semestre < 1 || semestre > 12) {
            throw new IllegalArgumentException("El semestre debe estar entre 1 y 12.");
        }

        Estudiante nuevo = new Estudiante(
                id.trim(), nombre.trim(), correo.trim(), carrera.trim(), semestre,
                hashContrasena(contrasenaPlano)
        );
        if (!gestorUsuarios.registrarUsuario(nuevo)) {
            throw new IllegalArgumentException("El ID o correo ya se encuentra registrado (RN-03).");
        }

        gestorHistorial.registrarEvento(
                "SIGN_UP",
                nuevo.getIdUsuario(),
                "Nuevo ESTUDIANTE registrado: " + nuevo.getNombre() + " (" + nuevo.getCarrera() + ").");
        return nuevo;
    }

    /**
     * Registra un nuevo miembro de Personal de Atencion validando el codigo institucional.
     */
    public PersonalAtencion registrarPersonal(String id, String nombre, String correo,
                                              String cargo, String idDependencia,
                                              String contrasenaPlano, String codigoAutorizacion) {
        validarDatosComunes(id, nombre, correo, contrasenaPlano);
        if (cargo == null || cargo.trim().isEmpty()) {
            throw new IllegalArgumentException("El cargo es obligatorio.");
        }
        if (idDependencia == null || idDependencia.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar una dependencia valida.");
        }
        if (!CODIGO_AUTORIZACION_PERSONAL.equals(codigoAutorizacion == null ? "" : codigoAutorizacion.trim())) {
            throw new IllegalArgumentException("Codigo de autorizacion institucional invalido.");
        }

        PersonalAtencion nuevo = new PersonalAtencion(
                id.trim(), nombre.trim(), correo.trim(), cargo.trim(), idDependencia.trim().toUpperCase(),
                hashContrasena(contrasenaPlano)
        );
        if (!gestorUsuarios.registrarUsuario(nuevo)) {
            throw new IllegalArgumentException("El ID o correo ya se encuentra registrado (RN-03).");
        }

        gestorHistorial.registrarEvento(
                "SIGN_UP",
                nuevo.getIdUsuario(),
                "Nuevo PERSONAL registrado: " + nuevo.getNombre() + " (" + nuevo.getIdDependenciaAsignada() + ").");
        return nuevo;
    }

    public void cerrarSesion() {
        if (usuarioActual != null) {
            gestorHistorial.registrarEvento(
                    "LOGOUT",
                    usuarioActual.getIdUsuario(),
                    "Cierre de sesion de " + usuarioActual.getNombre() + " (" + usuarioActual.getRol() + ").");
            usuarioActual = null;
        }
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    private void validarDatosComunes(String id, String nombre, String correo, String contrasenaPlano) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID / Cedula es obligatorio.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (correo == null || !correo.contains("@") || correo.trim().length() < 5) {
            throw new IllegalArgumentException("Ingrese un correo electronico valido.");
        }
        if (contrasenaPlano == null || contrasenaPlano.length() < LONGITUD_MINIMA_CLAVE) {
            throw new IllegalArgumentException("La contrasena debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres.");
        }
    }
}
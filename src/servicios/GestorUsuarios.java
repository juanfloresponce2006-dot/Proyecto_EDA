package servicios;

import estructuras.ArregloDinamico;
import estructuras.TablaHash;
import modelo.Usuario;

/**
 * Administra el registro CRUD de usuarios con doble indexacion manual en TablaHash:
 * - Por ID / Cedula: O(1) promedio.
 * - Por Correo institucional (en minusculas): O(1) promedio para autenticacion.
 */
public class GestorUsuarios {
    private final TablaHash<String, Usuario> tablaUsuarios;
    private final TablaHash<String, Usuario> tablaPorCorreo;
    private final ArregloDinamico<Usuario> listaUsuarios;

    public GestorUsuarios() {
        this.tablaUsuarios = new TablaHash<>(32);
        this.tablaPorCorreo = new TablaHash<>(32);
        this.listaUsuarios = new ArregloDinamico<>(20);
    }

    public boolean registrarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getIdUsuario() == null || usuario.getIdUsuario().trim().isEmpty()) {
            return false;
        }
        String id = usuario.getIdUsuario().trim();
        if (tablaUsuarios.contieneClave(id)) {
            return false; // RN-03: Unicidad de ID
        }
        String correoNorm = normalizarCorreo(usuario.getCorreo());
        if (!correoNorm.isEmpty() && tablaPorCorreo.contieneClave(correoNorm)) {
            return false; // Unicidad de correo para login
        }

        tablaUsuarios.insertar(id, usuario);
        if (!correoNorm.isEmpty()) {
            tablaPorCorreo.insertar(correoNorm, usuario);
        }
        listaUsuarios.agregar(usuario);
        return true;
    }

    public Usuario buscarPorId(String idUsuario) {
        if (idUsuario == null) return null;
        return tablaUsuarios.buscar(idUsuario.trim());
    }

    public Usuario buscarPorCorreo(String correo) {
        String correoNorm = normalizarCorreo(correo);
        if (correoNorm.isEmpty()) return null;
        return tablaPorCorreo.buscar(correoNorm);
    }

    /**
     * Busca un usuario por ID/Cedula o por correo institucional en O(1) promedio.
     */
    public Usuario buscarPorIdentificador(String identificador) {
        if (identificador == null || identificador.trim().isEmpty()) return null;
        Usuario u = buscarPorId(identificador);
        if (u != null) return u;
        return buscarPorCorreo(identificador);
    }

    public boolean modificarCorreo(String idUsuario, String nuevoCorreo) {
        Usuario u = buscarPorId(idUsuario);
        if (u == null || nuevoCorreo == null || nuevoCorreo.trim().isEmpty()) {
            return false;
        }
        String correoAnterior = normalizarCorreo(u.getCorreo());
        String correoNuevo = normalizarCorreo(nuevoCorreo);

        Usuario existente = tablaPorCorreo.buscar(correoNuevo);
        if (existente != null && existente != u) {
            return false; // Correo ya pertenece a otro usuario
        }

        if (!correoAnterior.isEmpty()) {
            tablaPorCorreo.eliminar(correoAnterior);
        }
        u.setCorreo(nuevoCorreo.trim());
        tablaPorCorreo.insertar(correoNuevo, u);
        return true;
    }

    public boolean eliminarUsuario(String idUsuario) {
        Usuario u = buscarPorId(idUsuario);
        if (u == null) return false;

        tablaUsuarios.eliminar(u.getIdUsuario());
        String correoNorm = normalizarCorreo(u.getCorreo());
        if (!correoNorm.isEmpty()) {
            tablaPorCorreo.eliminar(correoNorm);
        }
        for (int i = 0; i < listaUsuarios.getTamano(); i++) {
            if (listaUsuarios.obtener(i).getIdUsuario().equals(u.getIdUsuario())) {
                listaUsuarios.eliminar(i);
                break;
            }
        }
        return true;
    }

    public ArregloDinamico<Usuario> obtenerTodos() {
        return listaUsuarios;
    }

    private String normalizarCorreo(String correo) {
        return (correo == null) ? "" : correo.trim().toLowerCase();
    }
}
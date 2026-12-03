package servicios;

import estructuras.ArregloDinamico;
import estructuras.TablaHash;
import modelo.Usuario;

public class GestorUsuarios {
    private final TablaHash<String, Usuario> tablaUsuarios;
    private final ArregloDinamico<Usuario> listaUsuarios;

    public GestorUsuarios() {
        this.tablaUsuarios = new TablaHash<>(32);
        this.listaUsuarios = new ArregloDinamico<>(20);
    }

    public boolean registrarUsuario(Usuario usuario) {
        if (tablaUsuarios.contieneClave(usuario.getIdUsuario())) {
            return false; // RN-03: Unicidad
        }
        tablaUsuarios.insertar(usuario.getIdUsuario(), usuario);
        listaUsuarios.agregar(usuario);
        return true;
    }

    public Usuario buscarPorId(String idUsuario) {
        return tablaUsuarios.buscar(idUsuario);
    }

    public boolean modificarCorreo(String idUsuario, String nuevoCorreo) {
        Usuario u = tablaUsuarios.buscar(idUsuario);
        if (u == null) return false;
        u.setCorreo(nuevoCorreo);
        return true;
    }

    public boolean eliminarUsuario(String idUsuario) {
        if (!tablaUsuarios.eliminar(idUsuario)) return false;
        for (int i = 0; i < listaUsuarios.getTamano(); i++) {
            if (listaUsuarios.obtener(i).getIdUsuario().equals(idUsuario)) {
                listaUsuarios.eliminar(i);
                break;
            }
        }
        return true;
    }

    public ArregloDinamico<Usuario> obtenerTodos() {
        return listaUsuarios;
    }
}
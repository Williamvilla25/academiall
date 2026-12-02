package com.uniajc.controlador;

import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;

public class ControladorLogin {
    private final IUsuarioDAO usuarioDAO;
    private String ultimoError;

    public ControladorLogin(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public String getUltimoError() {
        return ultimoError;
    }

    /**
     * Valida si las credenciales corresponden a un usuario activo.
     */
    public boolean autenticar(String correo, String contrasena) {
        ultimoError = null;
        if (correo == null || correo.trim().isEmpty() || contrasena == null || contrasena.trim().isEmpty()) {
            ultimoError = "Por favor ingrese su correo institucional y contraseña.";
            return false;
        }

        Usuario usuario = usuarioDAO.buscarPorCorreo(correo.trim());
        if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
            ultimoError = impl.getUltimoError();
            return false;
        }

        if (usuario == null) {
            ultimoError = "El correo '" + correo.trim() + "' no se encuentra registrado en el sistema.";
            return false;
        }

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            ultimoError = "Acceso denegado: tu cuenta está en estado " + usuario.getEstado() + ". Contacta al administrador.";
            return false;
        }

        if (!contrasena.equals(usuario.getContrasena())) {
            ultimoError = "Contraseña incorrecta para el correo '" + correo.trim() + "'.";
            return false;
        }

        return true;
    }

    /**
     * Obtiene el usuario autenticado para fines de navegación de sesiones.
     */
    public Usuario obtenerUsuarioAutenticado(String correo, String contrasena) {
        if (autenticar(correo, contrasena)) {
            return usuarioDAO.buscarPorCorreo(correo.trim());
        }
        return null;
    }

    /**
     * Obtiene el rol del usuario especificado.
     */
    public RolUsuario validarRol(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        return usuario.getRol();
    }
}


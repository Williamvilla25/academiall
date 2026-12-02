package com.uniajc.controller;

import com.uniajc.controlador.ControladorLogin;
import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.modelo.ReporteGlobalDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ControladorLoginTest {

    private static class FakeUsuarioDAO implements IUsuarioDAO {
        private final Map<String, Usuario> usuarios = new HashMap<>();

        @Override public Usuario buscarPorCorreo(String correo) { return usuarios.get(correo); }
        @Override public Usuario buscarPorId(String idUsuario) { return null; }
        @Override public Usuario autenticar(String correo, String contrasena) { return null; }
        @Override public boolean insertar(Usuario usuario) { usuarios.put(usuario.getCorreo(), usuario); return true; }
        @Override public boolean actualizar(Usuario usuario) { return true; }
        @Override public boolean actualizarEstado(String idUsuario, EstadoUsuario estado) { return true; }
        @Override public List<Usuario> listarTodos() { return new ArrayList<>(usuarios.values()); }
        @Override public boolean crearUsuarioConSP(Usuario usuario, String extra1, String extra2, Integer semestre) { return false; }
        @Override public boolean cambiarEstadoConSP(String idUsuario, EstadoUsuario nuevoEstado) { return false; }
        @Override public ReporteGlobalDTO obtenerReporteMetricasGlobales() { return new ReporteGlobalDTO(); }
    }

    private ControladorLogin controlador;

    @BeforeEach
    void setUp() {
        FakeUsuarioDAO fakeDAO = new FakeUsuarioDAO();
        fakeDAO.insertar(new Usuario("U1", "Admin", "Uno", "admin@academiall.edu.co", "300", "admin123", EstadoUsuario.ACTIVO, RolUsuario.ADMINISTRADOR));
        fakeDAO.insertar(new Usuario("U2", "Est", "Bloq", "bloq@academiall.edu.co", "301", "pass123", EstadoUsuario.BLOQUEADO, RolUsuario.ESTUDIANTE));
        controlador = new ControladorLogin(fakeDAO);
    }

    @Test
    @DisplayName("Autenticación exitosa y validación de rol")
    void testAutenticacionExitosa() {
        assertTrue(controlador.autenticar("admin@academiall.edu.co", "admin123"));
        assertNull(controlador.getUltimoError());
        Usuario u = controlador.obtenerUsuarioAutenticado("admin@academiall.edu.co", "admin123");
        assertNotNull(u);
        assertEquals(RolUsuario.ADMINISTRADOR, controlador.validarRol(u));
    }

    @Test
    @DisplayName("Mensajes de error específicos y no ambiguos al fallar login")
    void testMensajesErrorEspecificos() {
        assertFalse(controlador.autenticar("", "123"));
        assertTrue(controlador.getUltimoError().contains("ingrese su correo"));

        assertFalse(controlador.autenticar("noexiste@academiall.edu.co", "123"));
        assertTrue(controlador.getUltimoError().contains("no se encuentra registrado"));

        assertFalse(controlador.autenticar("bloq@academiall.edu.co", "pass123"));
        assertTrue(controlador.getUltimoError().contains("BLOQUEADO"));

        assertFalse(controlador.autenticar("admin@academiall.edu.co", "incorrecta"));
        assertTrue(controlador.getUltimoError().contains("Contraseña incorrecta"));
    }
}

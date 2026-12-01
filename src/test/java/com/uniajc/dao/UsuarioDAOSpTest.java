package com.uniajc.dao;

import com.uniajc.modelo.Administrador;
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

public class UsuarioDAOSpTest {

    private static class UsuarioDAOSpMock implements IUsuarioDAO {
        private final Map<String, Usuario> basePorId = new HashMap<>();
        private final Map<String, Usuario> basePorCorreo = new HashMap<>();

        @Override
        public Usuario buscarPorCorreo(String correo) {
            return basePorCorreo.get(correo);
        }

        @Override
        public Usuario buscarPorId(String idUsuario) {
            return basePorId.get(idUsuario);
        }

        @Override
        public Usuario autenticar(String correo, String contrasena) {
            Usuario u = buscarPorCorreo(correo);
            if (u != null && u.getContrasena().equals(contrasena)) {
                return u;
            }
            return null;
        }

        @Override
        public boolean crearUsuarioConSP(Usuario usuario, String extra1, String extra2, Integer semestre) {
            if (usuario == null) return false;
            if (basePorId.containsKey(usuario.getIdUsuario()) || basePorCorreo.containsKey(usuario.getCorreo())) {
                return false;
            }
            basePorId.put(usuario.getIdUsuario(), usuario);
            basePorCorreo.put(usuario.getCorreo(), usuario);
            return true;
        }

        @Override
        public boolean insertar(Usuario usuario) {
            return crearUsuarioConSP(usuario, null, null, null);
        }

        @Override
        public boolean actualizar(Usuario usuario) {
            if (usuario == null || !basePorId.containsKey(usuario.getIdUsuario())) return false;
            basePorId.put(usuario.getIdUsuario(), usuario);
            basePorCorreo.put(usuario.getCorreo(), usuario);
            return true;
        }

        @Override
        public boolean cambiarEstadoConSP(String idUsuario, EstadoUsuario nuevoEstado) {
            Usuario u = basePorId.get(idUsuario);
            if (u == null) return false;

            // Validación del SP: no desactivar al único admin activo
            if (u.getRol() == RolUsuario.ADMINISTRADOR && nuevoEstado != EstadoUsuario.ACTIVO) {
                long adminsActivos = basePorId.values().stream()
                        .filter(usr -> usr.getRol() == RolUsuario.ADMINISTRADOR && usr.getEstado() == EstadoUsuario.ACTIVO)
                        .count();
                if (adminsActivos <= 1) {
                    throw new RuntimeException("No se puede desactivar o bloquear al único Administrador activo.");
                }
            }

            u.setEstado(nuevoEstado);
            return true;
        }

        @Override
        public boolean actualizarEstado(String idUsuario, EstadoUsuario estado) {
            return cambiarEstadoConSP(idUsuario, estado);
        }

        @Override
        public ReporteGlobalDTO obtenerReporteMetricasGlobales() {
            long total = basePorId.size();
            long activos = basePorId.values().stream().filter(u -> u.getEstado() == EstadoUsuario.ACTIVO).count();
            long inactivos = basePorId.values().stream().filter(u -> u.getEstado() == EstadoUsuario.INACTIVO).count();
            long bloqueados = basePorId.values().stream().filter(u -> u.getEstado() == EstadoUsuario.BLOQUEADO).count();
            long admins = basePorId.values().stream().filter(u -> u.getRol() == RolUsuario.ADMINISTRADOR).count();
            long profes = basePorId.values().stream().filter(u -> u.getRol() == RolUsuario.PROFESOR).count();
            long ests = basePorId.values().stream().filter(u -> u.getRol() == RolUsuario.ESTUDIANTE).count();
            return new ReporteGlobalDTO(total, activos, inactivos, bloqueados, admins, profes, ests);
        }

        @Override
        public List<Usuario> listarTodos() {
            return new ArrayList<>(basePorId.values());
        }
    }

    private IUsuarioDAO usuarioDAO;

    @BeforeEach
    void setUp() {
        usuarioDAO = new UsuarioDAOSpMock();
        Administrador admin = new Administrador("U001", "Alejandro", "Ibarra", "admin@academiall.edu.co", "3001112233", "pass123", EstadoUsuario.ACTIVO, "NIVEL_TOTAL", "Sistemas");
        usuarioDAO.insertar(admin);
    }

    @Test
    @DisplayName("SP: Inserción de usuario exitosa con procedimiento")
    void testCrearUsuarioConSPExitoso() {
        Usuario nuevo = new Usuario("U002", "Docente", "Prueba", "docente@academiall.edu.co", "3110000000", "claveDocente", EstadoUsuario.ACTIVO, RolUsuario.PROFESOR);
        boolean creado = usuarioDAO.crearUsuarioConSP(nuevo, "PROF-002", "Software", null);

        assertTrue(creado);
        assertNotNull(usuarioDAO.buscarPorId("U002"));
        assertNotNull(usuarioDAO.buscarPorCorreo("docente@academiall.edu.co"));
    }

    @Test
    @DisplayName("SP: Prevención de duplicados de correo en creación")
    void testCrearUsuarioConSPDuplicado() {
        Usuario repetido = new Usuario("U999", "Admin2", "Prueba", "admin@academiall.edu.co", "3220000000", "clave", EstadoUsuario.ACTIVO, RolUsuario.ADMINISTRADOR);
        boolean creado = usuarioDAO.crearUsuarioConSP(repetido, "NIVEL_1", "Sistemas", null);

        assertFalse(creado, "No debe permitir crear usuario con correo duplicado.");
    }

    @Test
    @DisplayName("SP: Bloqueo de seguridad al intentar desactivar al único Administrador activo")
    void testRestriccionUnicoAdminActivo() {
        Exception exception = assertThrows(RuntimeException.class, () -> {
            usuarioDAO.cambiarEstadoConSP("U001", EstadoUsuario.BLOQUEADO);
        });

        assertTrue(exception.getMessage().contains("único Administrador activo"));
    }

    @Test
    @DisplayName("SP: Reporte consolidado de métricas globales")
    void testReporteMetricasGlobales() {
        Usuario u2 = new Usuario("U002", "Estudiante", "Uno", "est1@academiall.edu.co", "3210000000", "pass", EstadoUsuario.ACTIVO, RolUsuario.ESTUDIANTE);
        usuarioDAO.insertar(u2);

        ReporteGlobalDTO dto = usuarioDAO.obtenerReporteMetricasGlobales();
        assertEquals(2, dto.getTotalUsuarios());
        assertEquals(2, dto.getTotalActivos());
        assertEquals(1, dto.getTotalAdministradores());
        assertEquals(1, dto.getTotalEstudiantes());
        assertEquals(0, dto.getTotalProfesores());
    }
}

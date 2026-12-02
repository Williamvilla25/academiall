package com.uniajc.model;

import com.uniajc.modelo.Administrador;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UsuarioTest {

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario(
                "U001",
                "Carlos",
                "Gómez",
                "carlos@academiall.edu.co",
                "3001234567",
                "clave123",
                EstadoUsuario.ACTIVO,
                RolUsuario.ESTUDIANTE
        );
    }

    @Test
    @DisplayName("Integridad de getters y setters de Usuario")
    void testGettersYSetters() {
        assertEquals("U001", usuario.getIdUsuario());
        assertEquals("Carlos", usuario.getNombre());
        assertEquals("Gómez", usuario.getApellido());
        assertEquals("carlos@academiall.edu.co", usuario.getCorreo());
        assertEquals("3001234567", usuario.getTelefono());
        assertEquals("clave123", usuario.getContrasena());
        assertEquals(EstadoUsuario.ACTIVO, usuario.getEstado());
        assertEquals(RolUsuario.ESTUDIANTE, usuario.getRol());

        usuario.actualizarDatos("Andrés", "Pérez", "3119876543");
        assertEquals("Andrés", usuario.getNombre());
        assertEquals("Pérez", usuario.getApellido());
        assertEquals("3119876543", usuario.getTelefono());
    }

    @Test
    @DisplayName("Transición de EstadoUsuario (ACTIVO -> BLOQUEADO -> INACTIVO)")
    void testTransicionEstadoUsuario() {
        assertTrue(usuario.iniciarSesion("clave123"));

        usuario.setEstado(EstadoUsuario.BLOQUEADO);
        assertEquals(EstadoUsuario.BLOQUEADO, usuario.getEstado());
        assertFalse(usuario.iniciarSesion("clave123"));

        usuario.setEstado(EstadoUsuario.INACTIVO);
        assertEquals(EstadoUsuario.INACTIVO, usuario.getEstado());
        assertFalse(usuario.iniciarSesion("clave123"));

        usuario.setEstado(EstadoUsuario.ACTIVO);
        assertTrue(usuario.iniciarSesion("clave123"));
    }

    @Test
    @DisplayName("Subclases Administrador, Profesor y Estudiante")
    void testSubclasesUsuario() {
        Administrador admin = new Administrador("A1", "Ana", "Ríos", "ana@academiall.edu.co", "300", "123", EstadoUsuario.ACTIVO, "TOTAL", "TI");
        Profesor prof = new Profesor("P1", "Luis", "Paz", "luis@academiall.edu.co", "301", "123", EstadoUsuario.ACTIVO, "BD", "PROF-1");
        Estudiante est = new Estudiante("E1", "Sofía", "Gil", "sofia@academiall.edu.co", "302", "123", EstadoUsuario.ACTIVO, "EST-1", "Software", 5);

        assertEquals(RolUsuario.ADMINISTRADOR, admin.getRol());
        assertEquals("TOTAL", admin.getNivelAcceso());
        assertEquals(RolUsuario.PROFESOR, prof.getRol());
        assertEquals("PROF-1", prof.getCodigoProfesor());
        assertEquals(RolUsuario.ESTUDIANTE, est.getRol());
        assertEquals(5, est.getSemestreActual());
    }
}

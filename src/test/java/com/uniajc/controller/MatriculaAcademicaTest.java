package com.uniajc.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.uniajc.controlador.ControladorAcademico;
import com.uniajc.dao.IMateriaDAO;
import com.uniajc.dao.IMatriculaDAO;
import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;

public class MatriculaAcademicaTest {

    private FakeMateriaDAO materiaDAO;
    private FakeMatriculaDAO matriculaDAO;
    private ControladorAcademico controlador;
    private Materia ingenieriaSoftware;

    @BeforeEach
    void setUp() {
        materiaDAO = new FakeMateriaDAO();
        matriculaDAO = new FakeMatriculaDAO();
        controlador = new ControladorAcademico(materiaDAO, matriculaDAO);

        ingenieriaSoftware = new Materia();
        ingenieriaSoftware.setCodigoMateria("MAT-412");
        ingenieriaSoftware.setNombreMateria("Ingeniería de Software II");
        ingenieriaSoftware.setCreditos(4);
        ingenieriaSoftware.setSemestre(5);
        materiaDAO.materias.add(ingenieriaSoftware);
    }

    // =========================================================
    // 1. Prevención de duplicados al matricular misma asignatura
    // =========================================================

    @Test
    void noDebePermitirDuplicarAsignaturaSiYaEstaInscrita() {
        boolean primera = controlador.matricularMateria("MAT-001", "EST-U005", ingenieriaSoftware);
        boolean duplicada = controlador.matricularMateria("MAT-002", "EST-U005", ingenieriaSoftware);

        assertTrue(primera);
        assertFalse(duplicada);
        assertEquals(1, matriculaDAO.guardadas.size());
    }

    @Test
    void debePermitirRematricularAsignaturaSiLaAnteriorFueCancelada() {
        boolean primera = controlador.matricularMateria("MAT-001", "EST-U005", ingenieriaSoftware);
        assertTrue(primera);

        boolean cancelada = controlador.cancelarMatricula("MAT-001");
        assertTrue(cancelada);

        boolean nuevaInscripcion = controlador.matricularMateria("MAT-002", "EST-U005", ingenieriaSoftware);
        assertTrue(nuevaInscripcion);
        assertEquals(2, matriculaDAO.guardadas.size());
        assertEquals(EstadoMatricula.CANCELADA, matriculaDAO.buscarPorId("MAT-001").getEstado());
        assertEquals(EstadoMatricula.INSCRITA, matriculaDAO.buscarPorId("MAT-002").getEstado());
    }

    // =========================================================
    // 2. Cambio de estado de matrícula (INSCRITA -> CANCELADA)
    // =========================================================

    @Test
    void debeCambiarEstadoDeInscritaACancelada() {
        controlador.matricularMateria("MAT-100", "EST-U005", ingenieriaSoftware);
        Matricula antes = matriculaDAO.buscarPorId("MAT-100");
        assertEquals(EstadoMatricula.INSCRITA, antes.getEstado());

        boolean resultadoCancelacion = controlador.cancelarMatricula("MAT-100");

        Matricula despues = matriculaDAO.buscarPorId("MAT-100");
        assertTrue(resultadoCancelacion);
        assertNotNull(despues);
        assertEquals(EstadoMatricula.CANCELADA, despues.getEstado());
    }

    @Test
    void noDebeCancelarUnaMatriculaQueYaEstaCancelada() {
        controlador.matricularMateria("MAT-101", "EST-U005", ingenieriaSoftware);
        assertTrue(controlador.cancelarMatricula("MAT-101"));

        boolean segundaCancelacion = controlador.cancelarMatricula("MAT-101");

        assertFalse(segundaCancelacion);
        assertEquals(EstadoMatricula.CANCELADA, matriculaDAO.buscarPorId("MAT-101").getEstado());
    }

    // =========================================================
    // 3. Validación de fechas con LocalDate y consistencia modelo
    // =========================================================

    @Test
    void debeMantenerConsistenciaDelModeloYFechaLocalDate() {
        LocalDate antesDeMatricular = LocalDate.now();
        boolean inscrita = controlador.matricularMateria("MAT-200", "EST-U005", ingenieriaSoftware);
        LocalDate despuesDeMatricular = LocalDate.now();

        assertTrue(inscrita);
        Matricula matricula = matriculaDAO.buscarPorId("MAT-200");

        assertNotNull(matricula);
        assertEquals("MAT-200", matricula.getIdMatricula());
        assertEquals("EST-U005", matricula.getCodigoEstudiantil());
        assertNotNull(matricula.getMateria());
        assertEquals("MAT-412", matricula.getMateria().getCodigoMateria());
        assertEquals("Ingeniería de Software II", matricula.getMateria().getNombreMateria());
        assertEquals(4, matricula.getMateria().getCreditos());
        assertEquals(5, matricula.getMateria().getSemestre());
        assertEquals(EstadoMatricula.INSCRITA, matricula.getEstado());

        assertNotNull(matricula.getFechaMatricula());
        assertFalse(matricula.getFechaMatricula().isBefore(antesDeMatricular));
        assertFalse(matricula.getFechaMatricula().isAfter(despuesDeMatricular));
    }

    @Test
    void debeAceptarFechaMatriculaExplicitamenteAsignadaConLocalDate() {
        LocalDate fechaEspecifica = LocalDate.of(2026, 11, 29);
        Matricula matricula = new Matricula("MAT-201", "EST-U005", ingenieriaSoftware);
        matricula.setEstado(EstadoMatricula.INSCRITA);
        matricula.setFechaMatricula(fechaEspecifica);

        assertEquals(fechaEspecifica, matricula.getFechaMatricula());
        assertEquals(2026, matricula.getFechaMatricula().getYear());
        assertEquals(11, matricula.getFechaMatricula().getMonthValue());
        assertEquals(29, matricula.getFechaMatricula().getDayOfMonth());
    }

    // =========================================================
    // Fakes en memoria para pruebas unitarias aisladas
    // =========================================================

    private static class FakeMateriaDAO implements IMateriaDAO {
        private final List<Materia> materias = new ArrayList<>();

        @Override
        public boolean guardar(Materia materia) {
            if (materia == null) {
                return false;
            }
            materias.add(materia);
            return true;
        }

        @Override
        public Materia buscarPorCodigo(String codigoMateria) {
            if (codigoMateria == null) {
                return null;
            }
            for (Materia m : materias) {
                if (codigoMateria.equalsIgnoreCase(m.getCodigoMateria())) {
                    return m;
                }
            }
            return null;
        }

        @Override
        public List<Materia> listarTodas() {
            return new ArrayList<>(materias);
        }

        @Override
        public List<Materia> listarPorProfesor(String idProfesor) {
            return new ArrayList<>(materias);
        }
    }

    private static class FakeMatriculaDAO implements IMatriculaDAO {
        private final List<Matricula> guardadas = new ArrayList<>();

        @Override
        public boolean guardar(Matricula matricula) {
            if (matricula.getEstado() == null) {
                matricula.setEstado(EstadoMatricula.INSCRITA);
            }
            if (matricula.getFechaMatricula() == null) {
                matricula.setFechaMatricula(LocalDate.now());
            }
            guardadas.add(matricula);
            return true;
        }

        @Override
        public Matricula buscarPorId(String idMatricula) {
            for (Matricula m : guardadas) {
                if (idMatricula.equalsIgnoreCase(m.getIdMatricula())) {
                    return m;
                }
            }
            return null;
        }

        @Override
        public List<Matricula> listarPorEstudiante(String codigoEstudiantil) {
            List<Matricula> resultado = new ArrayList<>();
            for (Matricula m : guardadas) {
                if (codigoEstudiantil.equalsIgnoreCase(m.getCodigoEstudiantil())) {
                    resultado.add(m);
                }
            }
            return resultado;
        }

        @Override
        public boolean actualizarEstado(String idMatricula, EstadoMatricula estado) {
            Matricula encontrada = buscarPorId(idMatricula);
            if (encontrada == null) {
                return false;
            }
            encontrada.setEstado(estado);
            return true;
        }

        @Override
        public boolean actualizarEstado1(Long idMatricula, EstadoMatricula estado) {
            return actualizarEstado(String.valueOf(idMatricula), estado);
        }

        @Override
        public void actualizarEstado(Long idMatricula, EstadoMatricula nuevoEstado) {
            actualizarEstado(String.valueOf(idMatricula), nuevoEstado);
        }
    }
}
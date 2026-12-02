package com.uniajc.controller;

import com.uniajc.controlador.ControladorNotas;
import com.uniajc.dao.ICalificacionDAO;
import com.uniajc.modelo.Calificacion;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.ResumenCursoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControladorNotasTest {

    private FakeCalificacionDAO fakeDAO;
    private ControladorNotas controladorNotas;

    @BeforeEach
    void setUp() {
        fakeDAO = new FakeCalificacionDAO();
        controladorNotas = new ControladorNotas(fakeDAO, null);
    }

    @Test
    void deberiaCalcularPromedioYProyectarEstado() {
        BigDecimal promedioAprobado = controladorNotas.calcularPromedio(
                new BigDecimal("4.0"),
                new BigDecimal("3.0"));
        assertEquals(new BigDecimal("3.50"), promedioAprobado);
        assertEquals("APROBADA", controladorNotas.proyectarEstado(promedioAprobado));

        BigDecimal promedioReprobado = controladorNotas.calcularPromedio(
                new BigDecimal("2.0"),
                new BigDecimal("2.5"));
        assertEquals(new BigDecimal("2.25"), promedioReprobado);
        assertEquals("REPROBADA", controladorNotas.proyectarEstado(promedioReprobado));

        assertEquals("INSCRITA", controladorNotas.proyectarEstado(null));
    }

    @Test
    void deberiaGuardarCalificacionValidaEnElDAO() throws Exception {
        controladorNotas.guardarCalificacion(
                " MAT-201 ",
                new BigDecimal("4.5"),
                new BigDecimal("4.0"),
                "Excelente");

        assertNotNull(fakeDAO.ultimaCalificacionGuardada);
        assertEquals("MAT-201", fakeDAO.ultimaCalificacionGuardada.getIdMatricula());
        assertEquals(new BigDecimal("4.25"), fakeDAO.ultimaCalificacionGuardada.getNotaFinal());
        assertEquals("Excelente", fakeDAO.ultimaCalificacionGuardada.getObservaciones());
    }

    @Test
    void deberiaRechazarMatriculaVaciaAlGuardar() {
        assertThrows(IllegalArgumentException.class, () -> controladorNotas.guardarCalificacion(
                "   ",
                new BigDecimal("3.5"),
                new BigDecimal("3.5"),
                null));
        assertNull(fakeDAO.ultimaCalificacionGuardada);
    }

    @Test
    void deberiaRechazarNotaFueraDeRangoAlGuardar() {
        assertThrows(IllegalArgumentException.class, () -> controladorNotas.guardarCalificacion(
                "MAT-202",
                new BigDecimal("5.5"),
                new BigDecimal("3.0"),
                null));
        assertNull(fakeDAO.ultimaCalificacionGuardada);
    }

    @Test
    void deberiaListarEstudiantesYObtenerResumen() throws Exception {
        EstudianteCalificacionDTO dto = new EstudianteCalificacionDTO();
        dto.setIdMatricula("MAT-300");
        dto.setNombreEstudiante("Ana Gómez");
        fakeDAO.estudiantesMock.add(dto);

        ResumenCursoDTO resumenMock = new ResumenCursoDTO();
        resumenMock.setTotalAlumnos(1);
        resumenMock.setAprobados(1);
        resumenMock.setReprobados(0);
        resumenMock.setPromedioGeneral(new BigDecimal("4.25"));
        fakeDAO.resumenMock = resumenMock;

        List<EstudianteCalificacionDTO> lista = controladorNotas.listarEstudiantesPorMateriaYProfesor("MAT101",
                "PROF01");
        ResumenCursoDTO resumen = controladorNotas.obtenerResumenCurso("MAT101");

        assertEquals(1, lista.size());
        assertEquals("MAT-300", lista.get(0).getIdMatricula());
        assertEquals(1, resumen.getTotalAlumnos());
        assertEquals(new BigDecimal("4.25"), resumen.getPromedioGeneral());
    }

    private static class FakeCalificacionDAO implements ICalificacionDAO {
        Calificacion ultimaCalificacionGuardada;
        final List<EstudianteCalificacionDTO> estudiantesMock = new ArrayList<>();
        ResumenCursoDTO resumenMock = new ResumenCursoDTO();

        @Override
        public void registrarOActualizarCalificacion(Calificacion calificacion) {
            this.ultimaCalificacionGuardada = calificacion;
        }

        @Override
        public List<EstudianteCalificacionDTO> listarEstudiantesPorMateriaYProfesor(String idMateria,
                String idProfesor) {
            return estudiantesMock;
        }

        @Override
        public ResumenCursoDTO obtenerResumenCurso(String idMateria) {
            return resumenMock;
        }

        @Override
        public ResumenCursoDTO obtenerResumenAcademicoCurso(String codigoMateria) {
            return resumenMock;
        }
    }
}
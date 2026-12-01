package com.uniajc.controlador;

import com.uniajc.dao.CalificacionDAOImpl;
import com.uniajc.dao.ICalificacionDAO;
import com.uniajc.modelo.Calificacion;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.ResumenCursoDTO;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ControladorNotas {

    private final ICalificacionDAO calificacionDAO;

    public ControladorNotas() {
        this.calificacionDAO = new CalificacionDAOImpl();
    }

    public ControladorNotas(ICalificacionDAO calificacionDAO) {
        this.calificacionDAO = calificacionDAO;
    }

    public BigDecimal calcularNotaFinalPreview(BigDecimal nota1, BigDecimal nota2) {
        return Calificacion.calcularPromedio(nota1, nota2);
    }

    public String proyectarEstado(BigDecimal notaFinal) {
        if (notaFinal == null) {
            return "INSCRITA";
        }
        return notaFinal.compareTo(new BigDecimal("3.0")) >= 0 ? "APROBADA" : "REPROBADA";
    }

    public void guardarCalificacion(String idMatricula, BigDecimal nota1, BigDecimal nota2, String observaciones)
            throws SQLException {
        if (idMatricula == null || idMatricula.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar una matrícula válida.");
        }
        Calificacion calificacion = new Calificacion(idMatricula, nota1, nota2, observaciones);
        calificacionDAO.registrarOActualizarCalificacion(calificacion);
    }

    public List<EstudianteCalificacionDTO> obtenerPlanillaDocente(String idMateria, String idProfesor)
            throws SQLException {
        return calificacionDAO.listarEstudiantesPorMateriaYProfesor(idMateria, idProfesor);
    }

    public ResumenCursoDTO obtenerEstadisticasCurso(String idMateria) throws SQLException {
        return calificacionDAO.obtenerResumenCurso(idMateria);
    }
}
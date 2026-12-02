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

    private static final BigDecimal UMBRAL_APROBACION = new BigDecimal("3.0");
    private final ICalificacionDAO calificacionDAO;

    public ControladorNotas() {
        this.calificacionDAO = new CalificacionDAOImpl();
    }

    public ControladorNotas(ICalificacionDAO calificacionDAO) {
        this.calificacionDAO = (calificacionDAO != null) ? calificacionDAO : new CalificacionDAOImpl();
    }

    public ControladorNotas(ICalificacionDAO calificacionDAO, Object matriculaDAO) {
        this.calificacionDAO = (calificacionDAO != null) ? calificacionDAO : new CalificacionDAOImpl();
    }

    public BigDecimal calcularPromedio(BigDecimal nota1, BigDecimal nota2) {
        return Calificacion.calcularPromedio(nota1, nota2);
    }

    public BigDecimal calcularNotaFinalPreview(BigDecimal nota1, BigDecimal nota2) {
        return calcularPromedio(nota1, nota2);
    }

    public boolean esAprobado(BigDecimal notaFinal) {
        return notaFinal != null && notaFinal.compareTo(UMBRAL_APROBACION) >= 0;
    }

    public String proyectarEstado(BigDecimal notaFinal) {
        if (notaFinal == null) {
            return "INSCRITA";
        }
        return esAprobado(notaFinal) ? "APROBADA" : "REPROBADA";
    }

    public void guardarCalificacion(String idMatricula, BigDecimal nota1, BigDecimal nota2, String observaciones)
            throws SQLException {
        if (idMatricula == null || idMatricula.isBlank()) {
            throw new IllegalArgumentException("El ID de matrícula es obligatorio.");
        }
        Calificacion calificacion = new Calificacion(idMatricula.trim(), nota1, nota2, observaciones);
        calificacionDAO.registrarOActualizarCalificacion(calificacion);
    }

    public List<EstudianteCalificacionDTO> listarEstudiantesPorMateriaYProfesor(String codigoMateria, String idProfesor)
            throws SQLException {
        return calificacionDAO.listarEstudiantesPorMateriaYProfesor(codigoMateria, idProfesor);
    }

    public ResumenCursoDTO obtenerResumenCurso(String codigoMateria) throws SQLException {
        return calificacionDAO.obtenerResumenCurso(codigoMateria);
    }
}
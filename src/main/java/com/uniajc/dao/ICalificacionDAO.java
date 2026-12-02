package com.uniajc.dao;

import com.uniajc.modelo.Calificacion;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.ResumenCursoDTO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public interface ICalificacionDAO {
    void registrarOActualizarCalificacion(Calificacion calificacion) throws SQLException;
    List<EstudianteCalificacionDTO> listarEstudiantesPorMateriaYProfesor(String idMateria, String idProfesor) throws SQLException;
    ResumenCursoDTO obtenerResumenCurso(String idMateria) throws SQLException;
    ResumenCursoDTO obtenerResumenAcademicoCurso(String codigoMateria) throws SQLException;
    default List<EstudianteCalificacionDTO> listarCalificacionesPorEstudiante(String idOEstadoEstudiante) throws SQLException {
        return new ArrayList<>();
    }
}
package com.uniajc.dao;

import com.uniajc.modelo.Calificacion;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.ResumenCursoDTO;
import com.uniajc.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CalificacionDAOImpl implements ICalificacionDAO {

    @Override
    public void registrarOActualizarCalificacion(Calificacion calificacion) throws SQLException {
        if (calificacion == null || calificacion.getIdMatricula() == null || calificacion.getIdMatricula().isBlank()) {
            throw new IllegalArgumentException("El ID de matrícula es obligatorio.");
        }
        Calificacion.validarRangoNota(calificacion.getNotaParcial1());
        Calificacion.validarRangoNota(calificacion.getNotaParcial2());

        String sql = "CALL sp_registrar_o_actualizar_calificacion(?, ?, ?, ?)";
        Connection conn = ConexionBD.obtenerInstancia().getConexion();

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, calificacion.getIdMatricula());
            cs.setBigDecimal(2, calificacion.getNotaParcial1());
            cs.setBigDecimal(3, calificacion.getNotaParcial2());

            if (calificacion.getObservaciones() != null && !calificacion.getObservaciones().isBlank()) {
                cs.setString(4, calificacion.getObservaciones().trim());
            } else {
                cs.setNull(4, Types.VARCHAR);
            }

            cs.execute();
        }
    }

    @Override
    public List<EstudianteCalificacionDTO> listarEstudiantesPorMateriaYProfesor(String idMateria, String idProfesor)
            throws SQLException {
        List<EstudianteCalificacionDTO> resultado = new ArrayList<>();
        String sql = "SELECT * FROM sp_listar_estudiantes_por_materia_profesor(?, ?)";
        Connection conn = ConexionBD.obtenerInstancia().getConexion();

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, idMateria);
            if (idProfesor != null && !idProfesor.isBlank()) {
                cs.setString(2, idProfesor);
            } else {
                cs.setNull(2, Types.VARCHAR);
            }

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    EstudianteCalificacionDTO dto = new EstudianteCalificacionDTO();
                    dto.setIdMatricula(rs.getString("id_matricula"));
                    dto.setCodigoEstudiante(rs.getString("codigo_estudiantil"));
                    dto.setNombreEstudiante(rs.getString("nombre_estudiante"));
                    dto.setNota1(rs.getBigDecimal("nota_parcial1"));
                    dto.setNota2(rs.getBigDecimal("nota_parcial2"));
                    dto.setNotaFinal(rs.getBigDecimal("nota_final"));
                    dto.setEstadoMatricula(rs.getString("estado_matricula"));
                    dto.setObservaciones(rs.getString("observaciones"));
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }

    @Override
    public ResumenCursoDTO obtenerResumenCurso(String idMateria) throws SQLException {
        return obtenerResumenAcademicoCurso(idMateria);
    }

    @Override
    public ResumenCursoDTO obtenerResumenAcademicoCurso(String codigoMateria) throws SQLException {
        ResumenCursoDTO resumen = new ResumenCursoDTO();
        String sql = "SELECT * FROM sp_resumen_academico_curso(?)";
        Connection conn = ConexionBD.obtenerInstancia().getConexion();

        try (CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, codigoMateria);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    resumen.setTotalAlumnos(rs.getInt("total_alumnos"));
                    resumen.setAprobados(rs.getInt("aprobados"));
                    resumen.setReprobados(rs.getInt("reprobados"));
                    BigDecimal promedio = rs.getBigDecimal("promedio_general");
                    resumen.setPromedioGeneral(promedio != null ? promedio : BigDecimal.ZERO);
                }
            }
        }
        return resumen;
    }

    @Override
    public List<EstudianteCalificacionDTO> listarCalificacionesPorEstudiante(String idOCodigoEstudiante) throws SQLException {
        List<EstudianteCalificacionDTO> resultado = new ArrayList<>();
        if (idOCodigoEstudiante == null || idOCodigoEstudiante.isBlank()) {
            return resultado;
        }
        String sql = "SELECT m.id_matricula, mat.codigo_materia, mat.nombre_materia, " +
                     "       c.nota_parcial1, c.nota_parcial2, c.nota_final, " +
                     "       m.estado::text AS estado_matricula, c.observaciones " +
                     "FROM matriculas m " +
                     "JOIN materias mat ON m.codigo_materia = mat.codigo_materia " +
                     "LEFT JOIN estudiantes e ON m.estudiante_id = e.id_usuario OR m.estudiante_id = e.codigo_estudiantil " +
                     "LEFT JOIN calificaciones c ON c.id_matricula = m.id_matricula " +
                     "WHERE m.estudiante_id = ? OR e.codigo_estudiantil = ? OR e.id_usuario = ? " +
                     "ORDER BY mat.semestre ASC, mat.nombre_materia ASC";
        Connection conn = ConexionBD.obtenerInstancia().getConexion();
        String param = idOCodigoEstudiante.trim();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            ps.setString(2, param);
            ps.setString(3, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EstudianteCalificacionDTO dto = new EstudianteCalificacionDTO();
                    dto.setIdMatricula(rs.getString("id_matricula"));
                    dto.setCodigoEstudiante(rs.getString("codigo_materia"));
                    dto.setNombreEstudiante(rs.getString("nombre_materia"));
                    dto.setNota1(rs.getBigDecimal("nota_parcial1"));
                    dto.setNota2(rs.getBigDecimal("nota_parcial2"));
                    dto.setNotaFinal(rs.getBigDecimal("nota_final"));
                    dto.setEstadoMatricula(rs.getString("estado_matricula"));
                    dto.setObservaciones(rs.getString("observaciones"));
                    resultado.add(dto);
                }
            }
        }
        return resultado;
    }
}
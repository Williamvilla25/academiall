package com.uniajc.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;
import com.uniajc.util.ConexionBD;
import com.uniajc.util.ErrorMensajeUtil;

public class MatriculaDAOImpl implements IMatriculaDAO {

    private String ultimoError;

    @Override
    public String getUltimoError() {
        return ultimoError;
    }

    private Connection obtenerConexion() throws SQLException {
        return ConexionBD.obtenerInstancia().getConexion();
    }

    /**
     * Inscribe una matrícula usando el procedimiento almacenado sp_inscribir_matricula
     * en PostgreSQL / Neon Tech.
     */
    public boolean inscribirConSP(Matricula matricula) {
        ultimoError = null;
        if (matricula == null) {
            ultimoError = "La matrícula no puede ser nula.";
            throw new IllegalArgumentException(ultimoError);
        }
        String codigoMateria = matricula.getMateria() != null
                ? matricula.getMateria().getCodigoMateria()
                : null;
        if (codigoMateria == null || codigoMateria.isBlank()) {
            ultimoError = "La matrícula debe tener una materia con código válido.";
            throw new IllegalArgumentException(ultimoError);
        }

        String callSql = "CALL sp_inscribir_matricula(?, ?, ?)";
        try {
            Connection conn = obtenerConexion();
            try (CallableStatement cs = conn.prepareCall(callSql)) {
                cs.setString(1, matricula.getIdMatricula());
                cs.setString(2, matricula.getCodigoEstudiantil());
                cs.setString(3, codigoMateria.trim());
                cs.execute();

                if (matricula.getFechaMatricula() == null) {
                    matricula.setFechaMatricula(LocalDate.now());
                }
                matricula.setEstado(EstadoMatricula.INSCRITA);
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            throw new RuntimeException(ultimoError, e);
        }
    }

    /**
     * Cancela una matrícula usando el procedimiento almacenado sp_cancelar_matricula
     * (valida que no tenga notas asentadas).
     */
    public boolean cancelarMatriculaConSP(String idMatricula) {
        ultimoError = null;
        if (idMatricula == null || idMatricula.isBlank()) {
            ultimoError = "El ID de matrícula es obligatorio para cancelar.";
            throw new IllegalArgumentException(ultimoError);
        }

        String callSql = "CALL sp_cancelar_matricula(?)";
        try {
            Connection conn = obtenerConexion();
            try (CallableStatement cs = conn.prepareCall(callSql)) {
                cs.setString(1, idMatricula.trim());
                cs.execute();
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            throw new RuntimeException(ultimoError, e);
        }
    }

    @Override
    public boolean guardar(Matricula matricula) {
        try {
            return inscribirConSP(matricula);
        } catch (RuntimeException e) {
            ultimoError = e.getMessage();
            System.err.println("Error al guardar matrícula: " + ultimoError);
            return false;
        }
    }

    @Override
    public Matricula buscarPorId(String idMatricula) {
        ultimoError = null;
        if (idMatricula == null || idMatricula.isBlank()) {
            return null;
        }

        String sql = "SELECT m.id_matricula, m.estudiante_id, m.fecha_matricula, m.estado, " +
                     "mat.codigo_materia, mat.nombre_materia, mat.creditos, mat.semestre " +
                     "FROM matriculas m " +
                     "JOIN materias mat ON m.codigo_materia = mat.codigo_materia " +
                     "WHERE m.id_matricula = ?";
        try {
            Connection conn = obtenerConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, idMatricula.trim());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearMatricula(rs);
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al buscar matrícula por ID: " + ultimoError);
        }
        return null;
    }

    @Override
    public List<Matricula> listarPorEstudiante(String codigoEstudiantil) {
        ultimoError = null;
        List<Matricula> lista = new ArrayList<>();
        if (codigoEstudiantil == null || codigoEstudiantil.isBlank()) {
            return lista;
        }

        String parametro = codigoEstudiantil.trim();
        String sql = "SELECT m.id_matricula, m.estudiante_id, m.fecha_matricula, m.estado, " +
                     "mat.codigo_materia, mat.nombre_materia, mat.creditos, mat.semestre " +
                     "FROM matriculas m " +
                     "JOIN materias mat ON m.codigo_materia = mat.codigo_materia " +
                     "LEFT JOIN estudiantes e ON m.estudiante_id = e.id_usuario OR m.estudiante_id = e.codigo_estudiantil " +
                     "WHERE m.estudiante_id = ? OR e.codigo_estudiantil = ? OR e.id_usuario = ? " +
                     "ORDER BY m.fecha_matricula DESC, m.id_matricula DESC";
        try {
            Connection conn = obtenerConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, parametro);
                pstmt.setString(2, parametro);
                pstmt.setString(3, parametro);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearMatricula(rs));
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al listar matrículas por estudiante: " + ultimoError);
        }
        return lista;
    }

    @Override
    public boolean actualizarEstado(String idMatricula, EstadoMatricula estado) {
        ultimoError = null;
        if (estado == EstadoMatricula.CANCELADA) {
            try {
                return cancelarMatriculaConSP(idMatricula);
            } catch (RuntimeException e) {
                ultimoError = e.getMessage();
                System.err.println("Error al cancelar matrícula con SP: " + ultimoError);
                return false;
            }
        }

        String sql = "UPDATE matriculas SET estado = ?::estado_matricula WHERE id_matricula = ?";
        try {
            Connection conn = obtenerConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, estado.name());
                pstmt.setString(2, idMatricula);
                pstmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al actualizar estado de matrícula: " + ultimoError);
            return false;
        }
    }

    @Override
    public boolean actualizarEstado1(Long idMatricula, EstadoMatricula estado) {
        if (idMatricula == null) {
            return false;
        }
        return actualizarEstado(String.valueOf(idMatricula), estado);
    }

    @Override
    public void actualizarEstado(Long idMatricula, EstadoMatricula nuevoEstado) {
        if (idMatricula != null) {
            actualizarEstado(String.valueOf(idMatricula), nuevoEstado);
        }
    }

    private Matricula mapearMatricula(ResultSet rs) throws SQLException {
        Matricula mat = new Matricula();
        mat.setIdMatricula(rs.getString("id_matricula"));
        mat.setCodigoEstudiantil(rs.getString("estudiante_id"));

        Date fecha = rs.getDate("fecha_matricula");
        mat.setFechaMatricula(fecha != null ? fecha.toLocalDate() : LocalDate.now());

        String estadoStr = rs.getString("estado");
        if (estadoStr != null) {
            mat.setEstado(EstadoMatricula.valueOf(estadoStr.trim().toUpperCase()));
        }

        Materia m = new Materia();
        m.setCodigoMateria(rs.getString("codigo_materia"));
        m.setNombreMateria(rs.getString("nombre_materia"));
        m.setCreditos(rs.getInt("creditos"));
        m.setSemestre(rs.getInt("semestre"));
        mat.setMateria(m);

        return mat;
    }
}
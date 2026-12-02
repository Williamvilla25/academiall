package com.uniajc.dao;

import com.uniajc.modelo.Materia;
import com.uniajc.util.ConexionBD;
import com.uniajc.util.ErrorMensajeUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAOImpl implements IMateriaDAO {

    private String ultimoError;

    @Override
    public String getUltimoError() {
        return ultimoError;
    }

    @Override
    public boolean guardar(Materia materia) {
        ultimoError = null;
        String sql = "INSERT INTO materias (codigo_materia, nombre_materia, creditos, semestre, profesor_id) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON CONFLICT (codigo_materia) DO UPDATE SET " +
                     "nombre_materia = EXCLUDED.nombre_materia, " +
                     "creditos = EXCLUDED.creditos, " +
                     "semestre = EXCLUDED.semestre, " +
                     "profesor_id = EXCLUDED.profesor_id";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, materia.getCodigoMateria());
                pstmt.setString(2, materia.getNombreMateria());
                pstmt.setInt(3, materia.getCreditos());
                pstmt.setInt(4, materia.getSemestre());
                if (materia.getProfesorId() != null && !materia.getProfesorId().isBlank()) {
                    pstmt.setString(5, materia.getProfesorId().trim());
                } else {
                    pstmt.setNull(5, Types.VARCHAR);
                }
                pstmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al guardar materia: " + ultimoError);
            return false;
        }
    }

    @Override
    public boolean asignarProfesor(String codigoMateria, String profesorId) {
        ultimoError = null;
        String sql = "UPDATE materias SET profesor_id = ? WHERE codigo_materia = ?";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (profesorId != null && !profesorId.isBlank()) {
                    pstmt.setString(1, profesorId.trim());
                } else {
                    pstmt.setNull(1, Types.VARCHAR);
                }
                pstmt.setString(2, codigoMateria);
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al asignar profesor: " + ultimoError);
            return false;
        }
    }

    @Override
    public Materia buscarPorCodigo(String codigoMateria) {
        ultimoError = null;
        String sql = "SELECT codigo_materia, nombre_materia, creditos, semestre, profesor_id FROM materias WHERE codigo_materia = ?";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, codigoMateria);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        Materia m = new Materia();
                        m.setCodigoMateria(rs.getString("codigo_materia"));
                        m.setNombreMateria(rs.getString("nombre_materia"));
                        m.setCreditos(rs.getInt("creditos"));
                        m.setSemestre(rs.getInt("semestre"));
                        m.setProfesorId(rs.getString("profesor_id"));
                        return m;
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al buscar materia por código: " + ultimoError);
        }
        return null;
    }

    @Override
    public List<Materia> listarPorProfesor(String codigoProfesor) {
        ultimoError = null;
        List<Materia> lista = new ArrayList<>();
        if (codigoProfesor == null || codigoProfesor.isBlank()) {
            return lista;
        }
        String sql = "SELECT m.codigo_materia, m.nombre_materia, m.creditos, m.semestre, m.profesor_id " +
                     "FROM materias m " +
                     "LEFT JOIN profesores p ON m.profesor_id = p.id_usuario " +
                     "WHERE m.profesor_id = ? OR p.codigo_profesor = ? " +
                     "ORDER BY m.codigo_materia ASC";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                String param = codigoProfesor.trim();
                pstmt.setString(1, param);
                pstmt.setString(2, param);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        Materia m = new Materia();
                        m.setCodigoMateria(rs.getString("codigo_materia"));
                        m.setNombreMateria(rs.getString("nombre_materia"));
                        m.setCreditos(rs.getInt("creditos"));
                        m.setSemestre(rs.getInt("semestre"));
                        m.setProfesorId(rs.getString("profesor_id"));
                        lista.add(m);
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al listar materias por profesor: " + ultimoError);
        }
        return lista;
    }

    @Override
    public List<Materia> listarTodas() {
        ultimoError = null;
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT m.codigo_materia, m.nombre_materia, m.creditos, m.semestre, m.profesor_id, " +
                     "       GREATEST(30 - COUNT(mat.id_matricula) FILTER (WHERE UPPER(TRIM(mat.estado::text)) = 'INSCRITA'), 0) AS cupos_disponibles " +
                     "FROM materias m " +
                     "LEFT JOIN matriculas mat ON m.codigo_materia = mat.codigo_materia " +
                     "GROUP BY m.codigo_materia, m.nombre_materia, m.creditos, m.semestre, m.profesor_id " +
                     "ORDER BY m.semestre ASC, m.codigo_materia ASC";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    Materia m = new Materia();
                    m.setCodigoMateria(rs.getString("codigo_materia"));
                    m.setNombreMateria(rs.getString("nombre_materia"));
                    m.setCreditos(rs.getInt("creditos"));
                    m.setSemestre(rs.getInt("semestre"));
                    m.setProfesorId(rs.getString("profesor_id"));
                    m.setCupoMaximo(30);
                    m.setCuposDisponibles(rs.getInt("cupos_disponibles"));
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al listar materias: " + ultimoError);
        }
        return lista;
    }
}

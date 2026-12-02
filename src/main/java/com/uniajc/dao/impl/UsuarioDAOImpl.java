package com.uniajc.dao.impl;

import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.modelo.Administrador;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.ReporteGlobalDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;
import com.uniajc.util.ConexionBD;
import com.uniajc.util.ErrorMensajeUtil;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAOImpl implements IUsuarioDAO {

    private String ultimoError = null;

    public String getUltimoError() {
        return ultimoError;
    }

    private static final String SELECT_BASE =
            "SELECT u.id_usuario, u.nombre, u.apellido, u.correo, u.telefono, u.contrasena, " +
            "       u.rol::text AS rol, u.estado::text AS estado, " +
            "       a.nivel_acceso, a.departamento, " +
            "       p.codigo_profesor, p.especialidad, " +
            "       e.codigo_estudiantil, e.programa_academico, e.semestre_actual " +
            "FROM usuarios u " +
            "LEFT JOIN administradores a ON u.id_usuario = a.id_usuario " +
            "LEFT JOIN profesores p ON u.id_usuario = p.id_usuario " +
            "LEFT JOIN estudiantes e ON u.id_usuario = e.id_usuario ";

    @Override
    public Usuario buscarPorCorreo(String correo) {
        ultimoError = null;
        if (correo == null || correo.trim().isBlank()) return null;
        String sql = SELECT_BASE + "WHERE u.correo = ?";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, correo.trim());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearUsuario(rs);
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error en buscarPorCorreo: " + ultimoError);
        }
        return null;
    }

    @Override
    public Usuario buscarPorId(String idUsuario) {
        ultimoError = null;
        if (idUsuario == null || idUsuario.trim().isBlank()) return null;
        String sql = SELECT_BASE + "WHERE u.id_usuario = ?";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, idUsuario.trim());
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return mapearUsuario(rs);
                    }
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error en buscarPorId: " + ultimoError);
        }
        return null;
    }

    @Override
    public Usuario autenticar(String correo, String contrasena) {
        Usuario usuario = buscarPorCorreo(correo);
        if (usuario != null && usuario.getContrasena() != null && usuario.getContrasena().equals(contrasena)) {
            return usuario;
        }
        return null;
    }

    /**
     * Inserción utilizando el Procedimiento Almacenado sp_crear_usuario_con_perfil
     * con fallback automático a SQL directo transaccional.
     */
    @Override
    public boolean crearUsuarioConSP(Usuario usuario, String extra1, String extra2, Integer semestre) {
        ultimoError = null;
        if (usuario == null) {
            ultimoError = "El usuario no puede ser nulo.";
            return false;
        }

        String sqlCall = "CALL sp_crear_usuario_con_perfil(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (CallableStatement cs = conn.prepareCall(sqlCall)) {
                cs.setString(1, usuario.getIdUsuario());
                cs.setString(2, usuario.getNombre());
                cs.setString(3, usuario.getApellido());
                cs.setString(4, usuario.getCorreo());
                cs.setString(5, usuario.getTelefono());
                cs.setString(6, usuario.getContrasena());
                cs.setString(7, usuario.getRol() != null ? usuario.getRol().name().toUpperCase() : "ESTUDIANTE");
                cs.setString(8, usuario.getEstado() != null ? usuario.getEstado().name().toUpperCase() : "ACTIVO");
                cs.setString(9, extra1);
                cs.setString(10, extra2);
                if (semestre != null) {
                    cs.setInt(11, semestre);
                } else {
                    cs.setNull(11, Types.INTEGER);
                }

                cs.execute();
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Aviso al ejecutar sp_crear_usuario_con_perfil: " + ultimoError + ". Intentando fallback transaccional...");
            return insertarFallback(usuario, extra1, extra2, semestre);
        }
    }

    @Override
    public boolean insertar(Usuario usuario) {
        String extra1 = null;
        String extra2 = null;
        Integer semestre = null;

        if (usuario instanceof Administrador admin) {
            extra1 = admin.getNivelAcceso();
            extra2 = admin.getDepartamento();
        } else if (usuario instanceof Profesor prof) {
            extra1 = prof.getCodigoProfesor();
            extra2 = prof.getEspecialidad();
        } else if (usuario instanceof Estudiante est) {
            extra1 = est.getCodigoEstudiantil();
            extra2 = est.getProgramaAcademico();
            semestre = est.getSemestreActual();
        }

        return crearUsuarioConSP(usuario, extra1, extra2, semestre);
    }

    private boolean insertarFallback(Usuario usuario, String extra1, String extra2, Integer semestre) {
        String sqlUsuario = "INSERT INTO usuarios (id_usuario, nombre, apellido, correo, telefono, contrasena, rol, estado) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?::rol_usuario, ?::estado_usuario)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerInstancia().getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, usuario.getIdUsuario());
                stmt.setString(2, usuario.getNombre());
                stmt.setString(3, usuario.getApellido());
                stmt.setString(4, usuario.getCorreo());
                stmt.setString(5, usuario.getTelefono());
                stmt.setString(6, usuario.getContrasena());
                stmt.setString(7, usuario.getRol() != null ? usuario.getRol().name().toUpperCase() : "ESTUDIANTE");
                stmt.setString(8, usuario.getEstado() != null ? usuario.getEstado().name().toUpperCase() : "ACTIVO");
                stmt.executeUpdate();
            }

            if (usuario.getRol() == RolUsuario.ADMINISTRADOR) {
                String sqlAdmin = "INSERT INTO administradores (id_usuario, nivel_acceso, departamento) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlAdmin)) {
                    stmt.setString(1, usuario.getIdUsuario());
                    stmt.setString(2, extra1 != null ? extra1 : "NIVEL_1");
                    stmt.setString(3, extra2 != null ? extra2 : "Sistemas");
                    stmt.executeUpdate();
                }
            } else if (usuario.getRol() == RolUsuario.PROFESOR) {
                String sqlProf = "INSERT INTO profesores (id_usuario, codigo_profesor, especialidad) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlProf)) {
                    stmt.setString(1, usuario.getIdUsuario());
                    stmt.setString(2, extra1 != null ? extra1 : "PROF-" + usuario.getIdUsuario());
                    stmt.setString(3, extra2 != null ? extra2 : "General");
                    stmt.executeUpdate();
                }
            } else if (usuario.getRol() == RolUsuario.ESTUDIANTE) {
                String sqlEst = "INSERT INTO estudiantes (id_usuario, codigo_estudiantil, programa_academico, semestre_actual) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlEst)) {
                    stmt.setString(1, usuario.getIdUsuario());
                    stmt.setString(2, extra1 != null ? extra1 : "EST-" + usuario.getIdUsuario());
                    stmt.setString(3, extra2 != null ? extra2 : "Ingeniería");
                    stmt.setInt(4, semestre != null ? semestre : 1);
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error en fallback de insertar usuario: " + ultimoError);
            if (conn != null) {
                try {
                    conn.rollback();
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    System.err.println("Error en rollback: " + ex.getMessage());
                }
            }
            return false;
        }
    }

    @Override
    public boolean actualizar(Usuario usuario) {
        ultimoError = null;
        String sqlUsuario = "UPDATE usuarios SET nombre = ?, apellido = ?, telefono = ?, contrasena = ?, " +
                            "rol = ?::rol_usuario, estado = ?::estado_usuario WHERE id_usuario = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerInstancia().getConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlUsuario)) {
                stmt.setString(1, usuario.getNombre());
                stmt.setString(2, usuario.getApellido());
                stmt.setString(3, usuario.getTelefono());
                stmt.setString(4, usuario.getContrasena());
                stmt.setString(5, usuario.getRol() != null ? usuario.getRol().name().toUpperCase() : "ESTUDIANTE");
                stmt.setString(6, usuario.getEstado() != null ? usuario.getEstado().name().toUpperCase() : "ACTIVO");
                stmt.setString(7, usuario.getIdUsuario());
                stmt.executeUpdate();
            }

            if (usuario instanceof Administrador admin) {
                String sqlAdmin = "INSERT INTO administradores (id_usuario, nivel_acceso, departamento) VALUES (?, ?, ?) " +
                                  "ON CONFLICT (id_usuario) DO UPDATE SET nivel_acceso = EXCLUDED.nivel_acceso, departamento = EXCLUDED.departamento";
                try (PreparedStatement stmt = conn.prepareStatement(sqlAdmin)) {
                    stmt.setString(1, admin.getIdUsuario());
                    stmt.setString(2, admin.getNivelAcceso());
                    stmt.setString(3, admin.getDepartamento());
                    stmt.executeUpdate();
                }
            } else if (usuario instanceof Profesor prof) {
                String sqlProf = "INSERT INTO profesores (id_usuario, codigo_profesor, especialidad) VALUES (?, ?, ?) " +
                                 "ON CONFLICT (id_usuario) DO UPDATE SET codigo_profesor = EXCLUDED.codigo_profesor, especialidad = EXCLUDED.especialidad";
                try (PreparedStatement stmt = conn.prepareStatement(sqlProf)) {
                    stmt.setString(1, prof.getIdUsuario());
                    stmt.setString(2, prof.getCodigoProfesor());
                    stmt.setString(3, prof.getEspecialidad());
                    stmt.executeUpdate();
                }
            } else if (usuario instanceof Estudiante est) {
                String sqlEst = "INSERT INTO estudiantes (id_usuario, codigo_estudiantil, programa_academico, semestre_actual) VALUES (?, ?, ?, ?) " +
                                "ON CONFLICT (id_usuario) DO UPDATE SET codigo_estudiantil = EXCLUDED.codigo_estudiantil, programa_academico = EXCLUDED.programa_academico, semestre_actual = EXCLUDED.semestre_actual";
                try (PreparedStatement stmt = conn.prepareStatement(sqlEst)) {
                    stmt.setString(1, est.getIdUsuario());
                    stmt.setString(2, est.getCodigoEstudiantil());
                    stmt.setString(3, est.getProgramaAcademico());
                    stmt.setInt(4, est.getSemestreActual());
                    stmt.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error en actualizar usuario: " + ultimoError);
            if (conn != null) {
                try {
                    conn.rollback();
                    conn.setAutoCommit(true);
                } catch (SQLException ex) {
                    System.err.println("Error en rollback: " + ex.getMessage());
                }
            }
            return false;
        }
    }

    /**
     * Cambio de estado consumiendo el Procedimiento Almacenado sp_cambiar_estado_usuario
     * que asegura que no se bloquee ni desactive al último administrador.
     */
    @Override
    public boolean cambiarEstadoConSP(String idUsuario, EstadoUsuario nuevoEstado) {
        ultimoError = null;
        if (idUsuario == null || nuevoEstado == null) {
            ultimoError = "Parámetros inválidos.";
            return false;
        }

        String sqlCall = "CALL sp_cambiar_estado_usuario(?, ?)";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (CallableStatement cs = conn.prepareCall(sqlCall)) {
                cs.setString(1, idUsuario);
                cs.setString(2, nuevoEstado.name().toUpperCase());
                cs.execute();
                return true;
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error al ejecutar sp_cambiar_estado_usuario: " + ultimoError);
            return false;
        }
    }

    @Override
    public boolean actualizarEstado(String idUsuario, EstadoUsuario estado) {
        return cambiarEstadoConSP(idUsuario, estado);
    }

    /**
     * Obtiene métricas globales consumiendo la función almacenada sp_reporte_metricas_globales()
     */
    @Override
    public ReporteGlobalDTO obtenerReporteMetricasGlobales() {
        String sql = "SELECT * FROM sp_reporte_metricas_globales()";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                if (rs.next()) {
                    return new ReporteGlobalDTO(
                            rs.getLong("total_usuarios"),
                            rs.getLong("total_activos"),
                            rs.getLong("total_inactivos"),
                            rs.getLong("total_bloqueados"),
                            rs.getLong("total_administradores"),
                            rs.getLong("total_profesores"),
                            rs.getLong("total_estudiantes")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Aviso al consultar sp_reporte_metricas_globales: " + e.getMessage() + ". Calculando en memoria...");
        }

        // Fallback en memoria si la función no estuviera disponible
        List<Usuario> lista = listarTodos();
        long activos = lista.stream().filter(u -> u.getEstado() == EstadoUsuario.ACTIVO).count();
        long inactivos = lista.stream().filter(u -> u.getEstado() == EstadoUsuario.INACTIVO).count();
        long bloqueados = lista.stream().filter(u -> u.getEstado() == EstadoUsuario.BLOQUEADO).count();
        long admins = lista.stream().filter(u -> u.getRol() == RolUsuario.ADMINISTRADOR).count();
        long profes = lista.stream().filter(u -> u.getRol() == RolUsuario.PROFESOR).count();
        long ests = lista.stream().filter(u -> u.getRol() == RolUsuario.ESTUDIANTE).count();

        return new ReporteGlobalDTO(lista.size(), activos, inactivos, bloqueados, admins, profes, ests);
    }

    @Override
    public List<Usuario> listarTodos() {
        ultimoError = null;
        List<Usuario> usuarios = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY u.id_usuario ASC";
        try {
            Connection conn = ConexionBD.obtenerInstancia().getConexion();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(mapearUsuario(rs));
                }
            }
        } catch (SQLException e) {
            ultimoError = ErrorMensajeUtil.traducirSQLException(e);
            System.err.println("Error en listarTodos: " + ultimoError);
        }
        return usuarios;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        String idUsuario = rs.getString("id_usuario");
        String nombre = rs.getString("nombre");
        String apellido = rs.getString("apellido");
        String correo = rs.getString("correo");
        String telefono = rs.getString("telefono");
        String contrasena = rs.getString("contrasena");
        
        String rolStr = rs.getString("rol");
        RolUsuario rol = parseRol(rolStr);

        String estadoStr = rs.getString("estado");
        EstadoUsuario estado = parseEstado(estadoStr);

        if (rol == RolUsuario.ADMINISTRADOR) {
            String nivelAcceso = rs.getString("nivel_acceso");
            String departamento = rs.getString("departamento");
            return new Administrador(idUsuario, nombre, apellido, correo, telefono, contrasena, estado, nivelAcceso, departamento);
        } else if (rol == RolUsuario.PROFESOR) {
            String especialidad = rs.getString("especialidad");
            String codigoProfesor = rs.getString("codigo_profesor");
            return new Profesor(idUsuario, nombre, apellido, correo, telefono, contrasena, estado, especialidad, codigoProfesor);
        } else if (rol == RolUsuario.ESTUDIANTE) {
            String codigoEstudiantil = rs.getString("codigo_estudiantil");
            String programaAcademico = rs.getString("programa_academico");
            int semestre = rs.getInt("semestre_actual");
            return new Estudiante(idUsuario, nombre, apellido, correo, telefono, contrasena, estado, codigoEstudiantil, programaAcademico, semestre);
        } else {
            return new Usuario(idUsuario, nombre, apellido, correo, telefono, contrasena, estado, rol);
        }
    }

    private RolUsuario parseRol(String rolStr) {
        if (rolStr == null) return RolUsuario.ESTUDIANTE;
        try {
            return RolUsuario.valueOf(rolStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return RolUsuario.ESTUDIANTE;
        }
    }

    private EstadoUsuario parseEstado(String estadoStr) {
        if (estadoStr == null) return EstadoUsuario.ACTIVO;
        try {
            return EstadoUsuario.valueOf(estadoStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return EstadoUsuario.ACTIVO;
        }
    }
}

package com.uniajc.util;

import java.sql.SQLException;

/**
 * Utilidad centralizada para traducir excepciones técnicas (SQL, red, SPs)
 * en mensajes claros y comprensibles para el usuario final.
 */
public final class ErrorMensajeUtil {

    private ErrorMensajeUtil() {}

    public static String traducirSQLException(SQLException e) {
        if (e == null) {
            return "Ocurrió un error desconocido al comunicarse con la base de datos.";
        }

        String sqlState = e.getSQLState();
        String rawMsg = e.getMessage() != null ? e.getMessage() : "";
        String lower = rawMsg.toLowerCase();

        // Errores de conexión / red
        if ((sqlState != null && sqlState.startsWith("08"))
                || lower.contains("connection")
                || lower.contains("conexión")
                || lower.contains("timeout")
                || lower.contains("unknownhost")
                || lower.contains("refused")) {
            return "No se pudo conectar con la base de datos (Neon Tech). Verifica tu conexión a internet o el archivo config.properties.";
        }

        // Violación de clave única (23505)
        if ("23505".equals(sqlState)) {
            if (lower.contains("correo")) {
                return "Ya existe un usuario registrado con ese correo institucional.";
            }
            if (lower.contains("id_usuario") || lower.contains("usuarios_pkey")) {
                return "El ID de usuario ingresado ya existe en el sistema.";
            }
            if (lower.contains("id_matricula")) {
                return "Ya existe una matrícula registrada con ese identificador.";
            }
            return "Registro duplicado: ya existe un registro con ese identificador único.";
        }

        // Violación de llave foránea (23503)
        if ("23503".equals(sqlState)) {
            return "Error de referencia: el usuario, estudiante, profesor o materia asociado no existe en la base de datos.";
        }

        // Violación de restricción CHECK (23514)
        if ("23514".equals(sqlState)) {
            return "Los datos ingresados no cumplen las restricciones permitidas (por ejemplo, rango de notas válido).";
        }

        // Función o procedimiento almacenado no encontrado (42883)
        if ("42883".equals(sqlState) || (lower.contains("function") && lower.contains("does not exist"))) {
            return "Falta un procedimiento almacenado en la base de datos. Ejecute el script 'procedimientos_almacenados.sql' en Neon Tech.";
        }

        // Excepciones de negocio lanzadas por Procedimientos Almacenados (RAISE EXCEPTION -> P0001)
        if ("P0001".equals(sqlState) || lower.contains("error:")) {
            return limpiarMensajePostgreSQL(rawMsg);
        }

        return limpiarMensajePostgreSQL(rawMsg);
    }

    public static String limpiarMensajePostgreSQL(String rawMsg) {
        if (rawMsg == null || rawMsg.isBlank()) {
            return "Ocurrió un error inesperado en la base de datos.";
        }
        String limpio = rawMsg.trim();
        // Quitar prefijo "ERROR:" de PostgreSQL
        if (limpio.regionMatches(true, 0, "ERROR:", 0, 6)) {
            limpio = limpio.substring(6).trim();
        }
        // Quitar traza técnica "Where: PL/pgSQL function ..." o "Where: función PL/pgSQL ..."
        int idxWhere = limpio.indexOf("\nWhere:");
        if (idxWhere == -1) {
            idxWhere = limpio.indexOf("Where:");
        }
        if (idxWhere == -1) {
            idxWhere = limpio.indexOf("\nDonde:");
        }
        if (idxWhere > 0) {
            limpio = limpio.substring(0, idxWhere).trim();
        }
        return limpio;
    }
}

-- ============================================================================
-- PROCEDIMIENTOS ALMACENADOS Y FUNCIONES - PROYECTO ACADEMIALL (UNIAJC)
-- PostgreSQL / Neon Tech
-- ============================================================================

-- ----------------------------------------------------------------------------
-- MÓDULO 1: SEGURIDAD, ADMINISTRACIÓN Y USUARIOS (Integrante 1: Alejandro Ibarra)
-- ----------------------------------------------------------------------------

-- 1. Inserción Atómica de Usuario y Perfil Especializado
CREATE OR REPLACE PROCEDURE sp_crear_usuario_con_perfil(
    IN p_id_usuario VARCHAR,
    IN p_nombre VARCHAR,
    IN p_apellido VARCHAR,
    IN p_correo VARCHAR,
    IN p_telefono VARCHAR,
    IN p_contrasena VARCHAR,
    IN p_rol VARCHAR,
    IN p_estado VARCHAR,
    IN p_campo_extra_1 VARCHAR,
    IN p_campo_extra_2 VARCHAR,
    IN p_semestre INT
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM usuarios WHERE id_usuario = p_id_usuario) THEN
        RAISE EXCEPTION 'El usuario con ID % ya existe.', p_id_usuario;
    END IF;

    IF EXISTS (SELECT 1 FROM usuarios WHERE correo = p_correo) THEN
        RAISE EXCEPTION 'El correo % ya se encuentra registrado.', p_correo;
    END IF;

    INSERT INTO usuarios (id_usuario, nombre, apellido, correo, telefono, contrasena, rol, estado)
    VALUES (
        p_id_usuario,
        p_nombre,
        p_apellido,
        p_correo,
        p_telefono,
        p_contrasena,
        p_rol::rol_usuario,
        p_estado::estado_usuario
    );

    IF UPPER(p_rol) = 'ADMINISTRADOR' THEN
        INSERT INTO administradores (id_usuario, nivel_acceso, departamento)
        VALUES (p_id_usuario, COALESCE(p_campo_extra_1, 'NIVEL_1'), COALESCE(p_campo_extra_2, 'Sistemas'));
    ELSIF UPPER(p_rol) = 'PROFESOR' THEN
        INSERT INTO profesores (id_usuario, codigo_profesor, especialidad)
        VALUES (p_id_usuario, COALESCE(p_campo_extra_1, 'PROF-' || p_id_usuario), COALESCE(p_campo_extra_2, 'General'));
    ELSIF UPPER(p_rol) = 'ESTUDIANTE' THEN
        INSERT INTO estudiantes (id_usuario, codigo_estudiantil, programa_academico, semestre_actual)
        VALUES (p_id_usuario, COALESCE(p_campo_extra_1, 'EST-' || p_id_usuario), COALESCE(p_campo_extra_2, 'Ingenieria'), COALESCE(p_semestre, 1));
    END IF;
END;
$$;

-- 2. Cambio Seguro de Estado de Usuario con Auditoría de Administrador Único
CREATE OR REPLACE PROCEDURE sp_cambiar_estado_usuario(
    IN p_id_usuario VARCHAR,
    IN p_nuevo_estado VARCHAR
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_rol rol_usuario;
    v_admins_activos INT;
BEGIN
    SELECT rol INTO v_rol FROM usuarios WHERE id_usuario = p_id_usuario;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Usuario con ID % no encontrado.', p_id_usuario;
    END IF;

    IF v_rol = 'ADMINISTRADOR' AND UPPER(p_nuevo_estado) <> 'ACTIVO' THEN
        SELECT COUNT(*) INTO v_admins_activos FROM usuarios WHERE rol = 'ADMINISTRADOR' AND estado = 'ACTIVO';
        IF v_admins_activos <= 1 THEN
            RAISE EXCEPTION 'No se puede desactivar o bloquear al único Administrador activo del sistema.';
        END IF;
    END IF;

    UPDATE usuarios SET estado = p_nuevo_estado::estado_usuario WHERE id_usuario = p_id_usuario;
END;
$$;

-- 3. Métricas Globales del Sistema para Dashboard Administrativo
CREATE OR REPLACE FUNCTION sp_reporte_metricas_globales()
RETURNS TABLE(
    total_usuarios BIGINT,
    total_activos BIGINT,
    total_inactivos BIGINT,
    total_bloqueados BIGINT,
    total_administradores BIGINT,
    total_profesores BIGINT,
    total_estudiantes BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        COUNT(*)::BIGINT AS total_usuarios,
        COUNT(*) FILTER (WHERE estado = 'ACTIVO')::BIGINT AS total_activos,
        COUNT(*) FILTER (WHERE estado = 'INACTIVO')::BIGINT AS total_inactivos,
        COUNT(*) FILTER (WHERE estado = 'BLOQUEADO')::BIGINT AS total_bloqueados,
        COUNT(*) FILTER (WHERE rol = 'ADMINISTRADOR')::BIGINT AS total_administradores,
        COUNT(*) FILTER (WHERE rol = 'PROFESOR')::BIGINT AS total_profesores,
        COUNT(*) FILTER (WHERE rol = 'ESTUDIANTE')::BIGINT AS total_estudiantes
    FROM usuarios;
END;
$$;

-- ----------------------------------------------------------------------------
-- MÓDULO 2: GESTIÓN ACADÉMICA Y MATRÍCULAS (Integrante 2: William Villa)
-- ----------------------------------------------------------------------------

-- 4. Inscripción de Matrícula con Validación de Cupo y Estado de Estudiante
CREATE OR REPLACE PROCEDURE sp_inscribir_matricula(
    IN p_id_matricula character varying,
    IN p_id_estudiante character varying,
    IN p_codigo_materia character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_id_estudiante_real VARCHAR(100);
    v_estado_usuario VARCHAR(30);
    v_cupo_maximo INTEGER := 30;
    v_inscritos_actuales INTEGER := 0;
    v_ya_inscrita INTEGER := 0;
BEGIN
    SELECT e.id_usuario, u.estado
      INTO v_id_estudiante_real, v_estado_usuario
      FROM estudiantes e
      LEFT JOIN usuarios u ON u.id_usuario = e.id_usuario
     WHERE e.codigo_estudiantil = p_id_estudiante
        OR e.id_usuario = p_id_estudiante
     LIMIT 1;

    IF v_id_estudiante_real IS NULL THEN
        RAISE EXCEPTION 'El estudiante con identificador % no existe.', p_id_estudiante;
    END IF;

    IF v_estado_usuario IS NOT NULL AND UPPER(TRIM(v_estado_usuario)) <> 'ACTIVO' THEN
        RAISE EXCEPTION 'El estudiante % no está ACTIVO (estado actual: %).', p_id_estudiante, v_estado_usuario;
    END IF;

    IF NOT EXISTS (
        SELECT 1 FROM materias WHERE codigo_materia = p_codigo_materia
    ) THEN
        RAISE EXCEPTION 'La materia con código % no existe.', p_codigo_materia;
    END IF;

    SELECT COUNT(*)
      INTO v_ya_inscrita
      FROM matriculas
     WHERE estudiante_id = v_id_estudiante_real
       AND codigo_materia = p_codigo_materia
       AND UPPER(TRIM(estado::text)) = 'INSCRITA';

    IF v_ya_inscrita > 0 THEN
        RAISE EXCEPTION 'El estudiante % ya tiene una matrícula INSCRITA en la materia %.', p_id_estudiante, p_codigo_materia;
    END IF;

    SELECT COUNT(*)
      INTO v_inscritos_actuales
      FROM matriculas
     WHERE codigo_materia = p_codigo_materia
       AND UPPER(TRIM(estado::text)) = 'INSCRITA';

    IF v_inscritos_actuales >= v_cupo_maximo THEN
        RAISE EXCEPTION 'No hay cupos disponibles en la materia % (cupo máximo: %).', p_codigo_materia, v_cupo_maximo;
    END IF;

    INSERT INTO matriculas (
        id_matricula,
        estudiante_id,
        codigo_materia,
        fecha_matricula,
        estado
    )
    VALUES (
        p_id_matricula,
        v_id_estudiante_real,
        p_codigo_materia,
        CURRENT_DATE,
        'INSCRITA'
    );
END;
$$;

-- 5. Cancelación Segura de Matrícula (Verificando que no tenga notas asentadas)
CREATE OR REPLACE PROCEDURE sp_cancelar_matricula(
    IN p_id_matricula character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_estado_actual VARCHAR(30);
    v_tiene_notas INTEGER;
BEGIN
    SELECT estado
      INTO v_estado_actual
      FROM matriculas
     WHERE id_matricula = p_id_matricula;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe la matrícula con id %.', p_id_matricula;
    END IF;

    IF UPPER(TRIM(v_estado_actual)) = 'CANCELADA' THEN
        RAISE EXCEPTION 'La matrícula % ya se encuentra CANCELADA.', p_id_matricula;
    END IF;

    SELECT COUNT(*)
      INTO v_tiene_notas
      FROM calificaciones
     WHERE id_matricula = p_id_matricula
       AND (nota_parcial1 IS NOT NULL OR nota_parcial2 IS NOT NULL OR nota_final IS NOT NULL);

    IF v_tiene_notas > 0 THEN
        RAISE EXCEPTION 'No se puede cancelar la matrícula % porque ya tiene notas asentadas.', p_id_matricula;
    END IF;

    UPDATE matriculas
       SET estado = 'CANCELADA'
     WHERE id_matricula = p_id_matricula;
END;
$$;

-- 6. Consulta de Oferta Académica con Cupos en Tiempo Real
CREATE OR REPLACE FUNCTION sp_listar_materias_con_cupos()
RETURNS TABLE(
    codigo_materia character varying,
    nombre_materia character varying,
    creditos integer,
    semestre integer,
    cupo_maximo integer,
    total_inscritos bigint,
    cupos_disponibles bigint
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT m.codigo_materia,
           m.nombre AS nombre_materia,
           m.creditos,
           m.semestre,
           COALESCE(m.cupo_maximo, 30) AS cupo_maximo,
           COUNT(mat.id_matricula) FILTER (WHERE UPPER(TRIM(mat.estado::text)) = 'INSCRITA') AS total_inscritos,
           GREATEST(
               COALESCE(m.cupo_maximo, 30)::BIGINT - COUNT(mat.id_matricula) FILTER (WHERE UPPER(TRIM(mat.estado::text)) = 'INSCRITA'),
               0::BIGINT
           ) AS cupos_disponibles
      FROM materias m
      LEFT JOIN matriculas mat ON m.codigo_materia = mat.codigo_materia
     GROUP BY m.codigo_materia, m.nombre, m.creditos, m.semestre, m.cupo_maximo
     ORDER BY m.semestre, m.nombre;
END;
$$;


-- ----------------------------------------------------------------------------
-- MÓDULO 3: DOCENTE, CALIFICACIONES Y REPORTES (Integrante 3: Juan Pablo Rubiano)
-- ----------------------------------------------------------------------------

-- 7. Registro o Actualización Transaccional de Calificación y Estado de Matrícula
CREATE OR REPLACE PROCEDURE sp_registrar_o_actualizar_calificacion(
    IN p_id_matricula VARCHAR,
    IN p_nota_parcial1 NUMERIC(4,2),
    IN p_nota_parcial2 NUMERIC(4,2),
    IN p_observaciones TEXT DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_nota_final NUMERIC(4,2);
    v_nuevo_estado VARCHAR(20);
BEGIN
    -- Validación estricta de rango [0.0, 5.0]
    IF p_nota_parcial1 IS NULL OR p_nota_parcial2 IS NULL
       OR p_nota_parcial1 < 0.0 OR p_nota_parcial1 > 5.0
       OR p_nota_parcial2 < 0.0 OR p_nota_parcial2 > 5.0 THEN
        RAISE EXCEPTION 'Las notas deben estar en el rango estricto de 0.0 a 5.0 (parcial1: %, parcial2: %).',
            p_nota_parcial1, p_nota_parcial2;
    END IF;

    -- Verificar existencia de la matrícula
    IF NOT EXISTS (SELECT 1 FROM matriculas WHERE id_matricula = p_id_matricula) THEN
        RAISE EXCEPTION 'No existe la matrícula con ID %.', p_id_matricula;
    END IF;

    -- Cálculo de nota final redondeada a 2 decimales
    v_nota_final := ROUND(((p_nota_parcial1 + p_nota_parcial2) / 2.0)::numeric, 2);

    -- Determinar estado académico según umbral 3.0
    IF v_nota_final >= 3.00 THEN
        v_nuevo_estado := 'APROBADA';
    ELSE
        v_nuevo_estado := 'REPROBADA';
    END IF;

    -- Insertar o actualizar en calificaciones
    IF EXISTS (SELECT 1 FROM calificaciones WHERE id_matricula = p_id_matricula) THEN
        UPDATE calificaciones
           SET nota_parcial1 = p_nota_parcial1,
               nota_parcial2 = p_nota_parcial2,
               nota_final = v_nota_final,
               observaciones = COALESCE(p_observaciones, observaciones)
         WHERE id_matricula = p_id_matricula;
    ELSE
        INSERT INTO calificaciones (
            id_matricula,
            nota_parcial1,
            nota_parcial2,
            nota_final,
            observaciones
        ) VALUES (
            p_id_matricula,
            p_nota_parcial1,
            p_nota_parcial2,
            v_nota_final,
            p_observaciones
        );
    END IF;

    -- Sincronizar estado en matriculas (ajusta ::estado_matricula si tu columna usa ese ENUM)
    UPDATE matriculas
       SET estado = v_nuevo_estado
     WHERE id_matricula = p_id_matricula;
END;
$$;

-- 8. Listado Consolidado de Estudiantes por Materia y Profesor
CREATE OR REPLACE FUNCTION sp_listar_estudiantes_por_materia_profesor(
    p_codigo_materia VARCHAR,
    p_id_profesor VARCHAR
)
RETURNS TABLE (
    id_matricula VARCHAR,
    codigo_estudiantil VARCHAR,
    nombre_estudiante VARCHAR,
    nota_parcial1 NUMERIC(4,2),
    nota_parcial2 NUMERIC(4,2),
    nota_final NUMERIC(4,2),
    estado_matricula VARCHAR,
    observaciones TEXT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        m.id_matricula::VARCHAR,
        COALESCE(e.codigo_estudiantil, u.id_usuario)::VARCHAR AS codigo_estudiantil,
        (u.nombre || ' ' || u.apellido)::VARCHAR AS nombre_estudiante,
        c.nota_parcial1,
        c.nota_parcial2,
        c.nota_final,
        m.estado::VARCHAR AS estado_matricula,
        c.observaciones
    FROM matriculas m
    INNER JOIN materias mat ON mat.codigo_materia = m.codigo_materia
    INNER JOIN usuarios u ON u.id_usuario = m.estudiante_id
    LEFT JOIN estudiantes e ON e.id_usuario = u.id_usuario
    LEFT JOIN calificaciones c ON c.id_matricula = m.id_matricula
    WHERE m.codigo_materia = p_codigo_materia
      AND (mat.id_profesor = p_id_profesor OR p_id_profesor IS NULL)
    ORDER BY nombre_estudiante ASC;
END;
$$;

-- 9. Resumen Académico por Curso / Materia
CREATE OR REPLACE FUNCTION sp_resumen_academico_curso(
    p_codigo_materia VARCHAR
)
RETURNS TABLE (
    total_alumnos BIGINT,
    aprobados BIGINT,
    reprobados BIGINT,
    promedio_general NUMERIC(4,2)
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        COUNT(m.id_matricula)::BIGINT AS total_alumnos,
        COUNT(*) FILTER (WHERE UPPER(TRIM(m.estado::text)) = 'APROBADA')::BIGINT AS aprobados,
        COUNT(*) FILTER (WHERE UPPER(TRIM(m.estado::text)) = 'REPROBADA')::BIGINT AS reprobados,
        COALESCE(ROUND(AVG(c.nota_final)::numeric, 2), 0.00)::NUMERIC(4,2) AS promedio_general
    FROM matriculas m
    LEFT JOIN calificaciones c ON c.id_matricula = m.id_matricula
    WHERE m.codigo_materia = p_codigo_materia;
END;
$$;

-- ----------------------------------------------------------------------------
-- MÓDULO 3: DOCENTE, CALIFICACIONES Y REPORTES (Integrante 3: Juan Pablo Rubiano)
-- ----------------------------------------------------------------------------

-- 7. Registro o Actualización de Calificaciones y Cierre Automático de Matrícula
CREATE OR REPLACE PROCEDURE sp_registrar_o_actualizar_calificacion(
    IN p_id_matricula VARCHAR,
    IN p_nota1 NUMERIC,
    IN p_nota2 NUMERIC,
    IN p_observaciones VARCHAR
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_nota_final NUMERIC(4,2);
    v_estado_mat VARCHAR(20);
    v_id_calif VARCHAR(50);
BEGIN
    IF p_nota1 IS NULL OR p_nota1 < 0 OR p_nota1 > 5 OR p_nota2 IS NULL OR p_nota2 < 0 OR p_nota2 > 5 THEN
        RAISE EXCEPTION 'Las notas deben estar en el rango de 0.0 a 5.0.';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM matriculas WHERE id_matricula = p_id_matricula) THEN
        RAISE EXCEPTION 'La matrícula % no existe.', p_id_matricula;
    END IF;

    v_nota_final := ROUND((p_nota1 + p_nota2) / 2.0, 2);
    v_estado_mat := CASE WHEN v_nota_final >= 3.0 THEN 'APROBADA' ELSE 'REPROBADA' END;

    SELECT id_calificacion INTO v_id_calif FROM calificaciones WHERE id_matricula = p_id_matricula LIMIT 1;

    IF v_id_calif IS NOT NULL THEN
        UPDATE calificaciones
           SET nota_parcial1 = p_nota1,
               nota_parcial2 = p_nota2,
               nota_final = v_nota_final,
               observaciones = p_observaciones
         WHERE id_calificacion = v_id_calif;
    ELSE
        INSERT INTO calificaciones (id_calificacion, id_matricula, nota_parcial1, nota_parcial2, nota_final, observaciones)
        VALUES ('CAL-' || p_id_matricula, p_id_matricula, p_nota1, p_nota2, v_nota_final, p_observaciones);
    END IF;

    UPDATE matriculas SET estado = v_estado_mat::estado_matricula WHERE id_matricula = p_id_matricula;
END;
$$;

-- 8. Listado de Estudiantes y Calificaciones por Materia y Profesor
CREATE OR REPLACE FUNCTION sp_listar_estudiantes_por_materia_profesor(
    p_codigo_materia VARCHAR,
    p_id_profesor VARCHAR
)
RETURNS TABLE(
    id_matricula VARCHAR,
    codigo_estudiantil VARCHAR,
    nombre_estudiante VARCHAR,
    nota_parcial1 NUMERIC,
    nota_parcial2 NUMERIC,
    nota_final NUMERIC,
    estado_matricula VARCHAR,
    observaciones TEXT
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        m.id_matricula::VARCHAR,
        COALESCE(e.codigo_estudiantil, m.estudiante_id)::VARCHAR AS codigo_estudiantil,
        TRIM(COALESCE(u.nombre, '') || ' ' || COALESCE(u.apellido, ''))::VARCHAR AS nombre_estudiante,
        c.nota_parcial1,
        c.nota_parcial2,
        c.nota_final,
        m.estado::VARCHAR AS estado_matricula,
        c.observaciones::TEXT
    FROM matriculas m
    JOIN materias mat ON m.codigo_materia = mat.codigo_materia
    LEFT JOIN estudiantes e ON m.estudiante_id = e.id_usuario OR m.estudiante_id = e.codigo_estudiantil
    LEFT JOIN usuarios u ON e.id_usuario = u.id_usuario
    LEFT JOIN calificaciones c ON c.id_matricula = m.id_matricula
    LEFT JOIN profesores p ON mat.profesor_id = p.id_usuario
    WHERE m.codigo_materia = p_codigo_materia
      AND UPPER(TRIM(m.estado::text)) <> 'CANCELADA'
      AND (p_id_profesor IS NULL OR mat.profesor_id IS NULL OR mat.profesor_id = p_id_profesor OR p.codigo_profesor = p_id_profesor)
    ORDER BY nombre_estudiante ASC;
END;
$$;

-- 9. Resumen Estadístico Académico del Curso
CREATE OR REPLACE FUNCTION sp_resumen_academico_curso(
    p_codigo_materia VARCHAR
)
RETURNS TABLE(
    total_alumnos INT,
    aprobados INT,
    reprobados INT,
    promedio_general NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    RETURN QUERY
    SELECT
        COUNT(m.id_matricula)::INT AS total_alumnos,
        COUNT(*) FILTER (WHERE UPPER(TRIM(m.estado::text)) = 'APROBADA')::INT AS aprobados,
        COUNT(*) FILTER (WHERE UPPER(TRIM(m.estado::text)) = 'REPROBADA')::INT AS reprobados,
        COALESCE(ROUND(AVG(c.nota_final), 2), 0.00) AS promedio_general
    FROM matriculas m
    LEFT JOIN calificaciones c ON c.id_matricula = m.id_matricula
    WHERE m.codigo_materia = p_codigo_materia
      AND UPPER(TRIM(m.estado::text)) <> 'CANCELADA';
END;
$$;

# Plan de Distribución - Entrega Final (Entrega 3)
### Proyecto: Academiall (UNIAJC)
**Equipo de Desarrollo:** Alejandro Ibarra, William Villa, Juan Pablo Rubiano  
**Fecha:** Noviembre 2026 | **Versión:** 3.0 Final

---

## 🎯 Objetivos de la Entrega 3 (Cierre del Proyecto)
1. **Base de Datos Avanzada:** Implementación y consumo de **Procedimientos Almacenados (Stored Procedures / Functions)** en PostgreSQL (Neon Tech).
2. **Mejora Visual y Experiencia de Usuario (UI/UX):** Rediseño moderno con Java Swing (FlatLaf/Nimbus, paleta de colores institucional, tablas estilizadas, badges de estado y feedback interactivo).
3. **Módulo de Calificaciones y Cierre Académico:** Registro docente de parciales, cálculo automático de notas definitivas y actualización de estados (`APROBADA` / `REPROBADA`).
4. **Reportes y Estadísticas del Sistema:** Métricas globales para administradores y métricas de rendimiento por curso para profesores.
5. **Calidad y Cobertura de Pruebas:** Validación exhaustiva con **JUnit 5** de todas las capas.

---

## 👥 Asignación Equitativa de Responsabilidades (3 Integrantes)

```mermaid
flowchart TD
    subgraph INT1 ["👤 INTEGRANTE 1: Alejandro Ibarra"]
        I1_1["Procedimientos Almacenados de Auditoría y Usuarios"]
        I1_2["Rediseño Visual: Login y Dashboard Administrador"]
        I1_3["Métricas Globales del Sistema"]
        I1_4["Pruebas Unitarias de Seguridad y SPs"]
    end

    subgraph INT2 ["👤 INTEGRANTE 2: William Villa"]
        I2_1["Procedimientos Almacenados de Matrículas y Cupos"]
        I2_2["Rediseño Visual: Módulo Académico y Estudiante"]
        I2_3["Control de Matrículas en Tiempo Real"]
        I2_4["Pruebas Unitarias Académicas y SPs"]
    end

    subgraph INT3 ["👤 INTEGRANTE 3: Juan Pablo Rubiano"]
        I3_1["Procedimientos Almacenados de Calificaciones"]
        I3_2["Rediseño Visual: Dashboard Docente Interactivo"]
        I3_3["Cálculo de Notas y Cierre Académico"]
        I3_4["Pruebas Unitarias de Notas y Precisión Decimal"]
    end
```

---

### 👤 INTEGRANTE 1 (Alejandro Ibarra): Seguridad, Administración, Procedimientos de Auditoría y Reportes Globales

#### 1. Procedimientos Almacenados en PostgreSQL (`procedimientos_almacenados.sql`)
- **`sp_crear_usuario_con_perfil`**:
  - Procedimiento transaccional que recibe los datos generales del usuario y según su rol inserta atómicamente en `usuarios` y en la tabla hija correspondiente (`administradores`, `profesores` o `estudiantes`).
  - Manejo de excepciones en SQL ante duplicados de `correo` o `id_usuario`.
- **`sp_cambiar_estado_usuario`**:
  - Actualiza el estado (`ACTIVO`, `INACTIVO`, `BLOQUEADO`) y valida que no se desactive al último administrador del sistema.
- **`sp_reporte_metricas_globales`**:
  - Función que retorna métricas consolidadas: total usuarios, activos/bloqueados por rol, porcentaje de ocupación del sistema.

#### 2. Capa Java (DAO, Controller y Modelo)
- Consumo de procedimientos almacenados en `UsuarioDAOImpl` usando `CallableStatement` (con fallback de contingencia).
- Creación de DTO `ReporteGlobalDTO` para alimentar los gráficos/paneles administrativos.
- Ajuste del flujo de inicio de sesión en `ControladorLogin` para registrar marcas de tiempo o sesiones activas.

#### 3. Mejora Visual y UX (Swing)
- **`VistaLogin` (Rediseño Moderno)**:
  - Diseño tipo tarjeta centrada con sombra, logotipo institucional, campos con placeholders/iconos y atajo de teclado (`Enter` para ingresar).
  - Enrutamiento correcto al dashboard según el rol autenticado:
    - `ADMINISTRADOR` $\rightarrow$ `VistaAdminDashboard`
    - `PROFESOR` $\rightarrow$ `VistaProfesorDashboard`
    - `ESTUDIANTE` $\rightarrow$ `VistaAcademica`
- **`VistaAdminDashboard` (Panel Ejecutivo)**:
  - Tarjetas superiores (*KPI Cards*) con indicadores: Total Usuarios, Administradores, Profesores y Estudiantes.
  - Tabla de usuarios con colores alternados y barra de búsqueda/filtro en tiempo real por nombre o correo.
  - Diálogo modal de creación con pestañas dinámicas según el rol seleccionado.

#### 4. Pruebas Unitarias (`src/test`)
- Pruebas JUnit 5 de invocación de `sp_cambiar_estado_usuario`.
- Validación de integridad de auditoría y reportes globales.

---

### 👤 INTEGRANTE 2 (William Villa): Módulo Académico, Oferta de Cursos, Matrículas y Cupos

#### 1. Procedimientos Almacenados en PostgreSQL (`procedimientos_almacenados.sql`)
- **`sp_inscribir_matricula`**:
  - Procedimiento para formalizar la matrícula: valida que el estudiante exista y esté `ACTIVO`, que la materia exista y que no posea ya una matrícula en estado `INSCRITA`.
  - Genera automáticamente la fecha actual (`CURRENT_DATE`) y asigna estado `INSCRITA`.
- **`sp_cancelar_matricula`**:
  - Cambia el estado a `CANCELADA` asegurando que no existan notas parciales ya asentadas por el docente.
- **`sp_listar_materias_con_cupos`**:
  - Función que retorna la lista de asignaturas junto con el total de estudiantes inscritos en cada una.

#### 2. Capa Java (DAO, Controller y Modelo)
- Actualización de `MatriculaDAOImpl` para consumir `sp_inscribir_matricula` y `sp_cancelar_matricula` con `CallableStatement`.
- Implementación completa de `buscarPorId` y `listarPorEstudiante` conectando directamente con las tablas de Neon Tech.
- Adaptación de `ControladorAcademico` para manejar cancelaciones y validaciones de prerrequisitos/cupos.

#### 3. Mejora Visual y UX (Swing)
- **`VistaAcademica` (Portal del Estudiante)**:
  - Panel dividido en dos pestañas o secciones claras:
    1. **Oferta Académica Disponible**: Tabla interactiva de asignaturas con créditos y semestre. Botón de acción rápida **"Matricular Asignatura"**.
    2. **Mis Asignaturas Inscritas**: Tabla personal del estudiante con sus materias actuales, código de matrícula y estado. Botón de **"Cancelar Matrícula"** con diálogo de confirmación.
  - Panel superior con resumen del estudiante: Nombre, Código Estudiantil, Carrera y Semestre actual.
  - Notificaciones emergentes tipo Toast/Banner visual tras matricular o cancelar con éxito.

#### 4. Pruebas Unitarias (`src/test`)
- Pruebas unitarias de prevención de duplicados al matricular una misma asignatura.
- Pruebas de cambio de estado de matrícula (`INSCRITA` $\rightarrow$ `CANCELADA`).
- Validación de fechas con `LocalDate` y consistencia del modelo `Matricula`.

---

### 👤 INTEGRANTE 3 (Juan Pablo Rubiano): Módulo Docente, Calificaciones, Cierre y Promedios

#### 1. Procedimientos Almacenados en PostgreSQL (`procedimientos_almacenados.sql`)
- **`sp_registrar_o_actualizar_calificacion`**:
  - Procedimiento transaccional para guardar o actualizar notas de un estudiante.
  - Valida rango estricto ($0.0 \le nota \le 5.0$).
  - Calcula la `nota_final = ROUND((p_nota1 + p_nota2) / 2.0, 2)`.
  - Inserta/actualiza en `calificaciones` y actualiza automáticamente el estado en `matriculas`: si `nota_final >= 3.0` $\rightarrow$ `'APROBADA'`, si es menor $\rightarrow$ `'REPROBADA'`.
- **`sp_listar_estudiantes_por_materia_profesor`**:
  - Retorna la lista consolidada de alumnos inscritos en una asignatura del docente con sus notas parciales, definitiva y estado.
- **`sp_resumen_academico_curso`**:
  - Calcula el promedio grupal, número de alumnos aprobados y reprobados de un curso específico.

#### 2. Capa Java (DAO, Controller y Modelo)
- **Corrección de inconsistencia de tipo**: migrar `Long idMatricula` $\rightarrow$ `String idMatricula` en `Calificacion.java`, `ICalificacionDAO` y `CalificacionDAOImpl`.
- Incorporar atributos `idCalificacion` y `notaFinal` con precisión `BigDecimal`.
- Implementación de llamada al SP con `CallableStatement` en `CalificacionDAOImpl`.
- Creación del DTO `EstudianteCalificacionDTO` para consolidar datos en la vista docente.

#### 3. Mejora Visual y UX (Swing)
- **`VistaProfesorDashboard` (Panel Docente Interactivo)**:
  - **Selector de Asignaturas**: `JComboBox` con las materias asignadas al profesor logueado. Al cambiar de asignatura, la tabla de alumnos se actualiza automáticamente.
  - **Tabla de Calificaciones Estilizada**: Columnas para Matrícula, Código, Nombre Alumno, Parcial 1, Parcial 2, Nota Final, Estado (Badge verde para `APROBADA`, rojo para `REPROBADA`, azul para `INSCRITA`) y Observaciones.
  - **Precarga al Clic**: Al seleccionar una fila de la tabla, las notas y observaciones se precargan en el formulario inferior.
  - **Cálculo en Vivo**: Etiqueta que previsualiza el promedio y el estado proyectado mientras el profesor digita las notas.
  - **Modal de Estadísticas del Curso**: Botón que muestra en una ventana emergente: Total Alumnos, % de Aprobados, % de Reprobados y Promedio General del Curso.

#### 4. Pruebas Unitarias (`src/test`)
- `testCalcularPromedioFinalAprobado()` y `testCalcularPromedioFinalReprobado()`.
- `testPrecisionDecimalBigDecimal()` con redondeo `RoundingMode.HALF_UP`.
- `testValidacionRangoNotas()` con excepciones ante notas $< 0.0$ o $> 5.0$.

---

## 📊 Matriz Comparativa de Distribución

| Componente / Tarea | Integrante 1 (Alejandro) | Integrante 2 (William) | Integrante 3 (Juan Pablo) |
| :--- | :---: | :---: | :---: |
| **Procedimientos Almacenados (SQL)** | `sp_crear_usuario`, `sp_cambiar_estado`, `sp_reporte_metricas` | `sp_inscribir_matricula`, `sp_cancelar_matricula`, `sp_cupos` | `sp_registrar_calificacion`, `sp_alumnos_materia`, `sp_resumen_curso` |
| **Vistas a Rediseñar / Mejorar** | `VistaLogin`, `VistaAdminDashboard` | `VistaAcademica` (Portal Estudiante) | `VistaProfesorDashboard` |
| **Capa Controladores / Servicios** | `ControladorLogin`, Reportes Generales | `ControladorAcademico` | `ControladorNotas` |
| **Capa DAO / Persistencia** | `UsuarioDAOImpl` + `CallableStatement` | `MatriculaDAOImpl` + `CallableStatement` | `CalificacionDAOImpl` + `CallableStatement` |
| **Modelos y DTOs Asignados** | `Usuario`, `Administrador`, `ReporteGlobalDTO` | `Matricula`, `Materia`, `MatriculaDetalleDTO` | `Calificacion`, `EstudianteCalificacionDTO` |
| **Enfoque de Pruebas Unitarias** | Seguridad, Roles y Transacciones | Inscripciones, Duplicados y Fechas | Notas, Precisión Decimal y Aprobación |

---

## 🛠️ Plan de Ejecución e Integración

1. **Paso 1 (Base de Datos):** Consolidar todos los procedimientos almacenados en el archivo [`procedimientos_almacenados.sql`](file:///c:/Users/ASUS/Documents/412/academiall/procedimientos_almacenados.sql) y ejecutarlos en Neon Tech.
2. **Paso 2 (DAOs & Controladores):** Cada integrante implementa la llamada a sus respectivos SPs mediante `CallableStatement`.
3. **Paso 3 (Interfaces Gráficas):** Aplicar mejoras visuales en Swing (paleta de colores moderna, tablas con selección interactiva y mensajes claros).
4. **Paso 4 (Verificación):** Ejecución general de pruebas con `mvn clean test` garantizando 0 errores y compilación limpia.

# Plan de Trabajo y Pendientes - Integrante 3 (Juan Pablo Rubiano)
### Módulo Docente, Calificaciones, Procedimientos Almacenados y Reportes

---

## 📌 1. Diagnóstico del Estado Actual del Trabajo 3

Al revisar el código actual del proyecto, se identificó lo siguiente:

| Componente | Estado Actual | Observación / Brecha Encontrada |
| :--- | :---: | :--- |
| **`Calificacion.java`** | 🟡 Parcial | Atributo `idMatricula` es tipo `Long`, pero en la BD y en `Matricula.java` es `VARCHAR`/`String`. Falta cálculo de nota final y método de verificación en el modelo según el diagrama de clases (`README.md`). |
| **`ICalificacionDAO.java`** | 🟡 Parcial | Métodos usan `Long idMatricula` en vez de `String idMatricula`. Falta método para listar estudiantes/matrículas asociadas al profesor. |
| **`CalificacionDAOImpl.java`** | 🟡 Parcial | La tabla en Neon Tech usa `id_calificacion VARCHAR`, `id_matricula VARCHAR`, `nota_final NUMERIC`. La implementación no calcula ni guarda `nota_final` en BD, ni genera `id_calificacion`. |
| **`ControladorNotas.java`** | 🟡 Parcial | Falta conectar con la vista docente para listar los cursos asignados al profesor y cargar la tabla de estudiantes matriculados. |
| **`VistaProfesorDashboard.java`** | 🔴 Incompleto | Es un esqueleto gráfico básico: no tiene eventos de controlador, no carga datos reales de Neon Tech, no tiene diseño ergonómico/moderno ni tabla estilizada. |
| **Procedimientos Almacenados** | 🔴 Pendiente | El archivo `procedimientos_almacenados.sql` está completamente vacío. |
| **Pruebas Unitarias** | 🟢 Avanzado | `CalificacionTest` y `ControladorNotasTest` existen, pero requieren verificación integral con tipos consistentes (`String idMatricula`). |

---

## 🚀 2. División de Tareas por Fases de Desarrollo

```mermaid
flowchart LR
    A["Fase 1: Base de Datos & SPs"] --> B["Fase 2: Modelo & Capa DAO"]
    B --> C["Fase 3: Controlador de Negocio"]
    C --> D["Fase 4: Rediseño Visual (UI)"]
    D --> E["Fase 5: Pruebas & Integración"]
```

---

### 📦 FASE 1: Base de Datos & Procedimientos Almacenados (PostgreSQL / Neon Tech)

Crear y documentar los procedimientos y funciones almacenadas en `procedimientos_almacenados.sql`:

1. **`sp_registrar_o_actualizar_calificacion`**:
   - **Parámetros**: `p_id_calificacion VARCHAR`, `p_id_matricula VARCHAR`, `p_nota1 NUMERIC`, `p_nota2 NUMERIC`, `p_observaciones TEXT`.
   - **Lógica en BD**:
     - Valida rango de notas ($0.0 \le nota \le 5.0$).
     - Calcula automáticamente la `nota_final = ROUND((p_nota1 + p_nota2) / 2.0, 2)`.
     - Inserta o actualiza la fila en `calificaciones` (`ON CONFLICT (id_matricula) DO UPDATE`).
     - Actualiza el estado de la matrícula en la tabla `matriculas`: si `nota_final >= 3.0` $\rightarrow$ `'APROBADA'`, de lo contrario $\rightarrow$ `'REPROBADA'`.
2. **`sp_listar_estudiantes_por_profesor`**:
   - **Parámetros**: `p_codigo_profesor VARCHAR` o `p_id_usuario_profesor VARCHAR`.
   - **Lógica**: Devuelve cursor/tabla con: `id_matricula`, `codigo_estudiantil`, `nombre_estudiante`, `codigo_materia`, `nombre_materia`, `nota_parcial1`, `nota_parcial2`, `nota_final`, `estado_matricula`, `observaciones`.
3. **`sp_reporte_estadisticas_curso`**:
   - Genera métricas por curso: total matriculados, número de aprobados, número de reprobados y promedio general del curso.

---

### 🧱 FASE 2: Ajuste del Modelo y Capa de Datos (DAO)

1. **Corrección de tipos en `Calificacion.java`**:
   - Cambiar `Long idMatricula` $\rightarrow$ `String idMatricula` (para concordar con `Matricula.java` y con el tipo `VARCHAR` de PostgreSQL).
   - Agregar atributo `idCalificacion` y `notaFinal` (`BigDecimal`).
   - Implementar método `calcularPromedioFinal()` y `verificarAprobacion()` en el modelo.
2. **Refactorización de `ICalificacionDAO.java`**:
   ```java
   public interface ICalificacionDAO {
       boolean registrarCalificacionConSP(Calificacion calificacion);
       Optional<Calificacion> buscarPorMatriculaId(String idMatricula);
       List<FilaEstudianteProfesorDTO> listarEstudiantesPorProfesor(String idProfesor);
       boolean guardarOActualizar(Calificacion calificacion);
   }
   ```
3. **Implementación en `CalificacionDAOImpl.java`**:
   - Implementar invocación mediante `CallableStatement` para el procedimiento almacenado `sp_registrar_o_actualizar_calificacion`.
   - Soporte para fallback directo con `PreparedStatement` transaccional.
   - Consulta con `JOIN` entre `matriculas`, `estudiantes`, `usuarios` y `calificaciones` para alimentar la tabla del profesor.

---

### 🧠 FASE 3: Controlador de Notas (`ControladorNotas.java`)

1. **Inyección de dependencias consistente**:
   - Inyectar `ICalificacionDAO`, `IMatriculaDAO` e `IMateriaDAO`.
2. **Métodos de servicio**:
   - `List<Materia> obtenerMateriasDocente(String idProfesor)`
   - `List<FilaEstudianteDTO> obtenerEstudiantesPorCurso(String codigoMateria)`
   - `boolean guardarCalificacion(String idMatricula, BigDecimal p1, BigDecimal p2, String obs)`
   - Manejo centralizado de excepciones de validación (`IllegalArgumentException`) con mensajes amigables para la UI.

---

### 🎨 FASE 4: Mejora Visual de la Interfaz Docente (`VistaProfesorDashboard.java`)

Transformar el formulario actual en un panel administrativo moderno y ergonómico:

1. **Header Institucional y Perfil del Docente**:
   - Título estilizado, nombre del profesor autenticado, especialidad y botón de **Cerrar Sesión** o **Volver al Login**.
2. **Selector de Asignatura (Filtro Superior)**:
   - `JComboBox<Materia>` que liste sólo las materias asignadas a ese profesor (tomadas de Neon Tech).
   - Al seleccionar una materia, la tabla se refresca automáticamente con los alumnos inscritos.
3. **Tabla Interactiva de Calificaciones**:
   - Columnas: `ID Matrícula`, `Cód. Estudiante`, `Nombre Completo`, `Parcial 1 (50%)`, `Parcial 2 (50%)`, `Definitiva`, `Estado`, `Observaciones`.
   - Renderizado con colores según estado: badge verde para `APROBADA`, badge rojo para `REPROBADA`, badge azul para `INSCRITA`.
   - Selección de fila: al hacer clic en un estudiante, sus notas actuales se precargan en el formulario inferior para edición rápida.
4. **Formulario de Digitación con Validación en Vivo**:
   - Inputs estilizados para `Parcial 1`, `Parcial 2` y `Observaciones`.
   - Etiqueta en tiempo real que calcule el promedio mientras el docente digita las notas antes de guardar.
   - Botones destacados: **"Guardar / Actualizar Nota"**, **"Limpiar Campos"** y **"Exportar Resumen"**.
5. **Modal/Ventana de Reporte Estadístico**:
   - Botón **"Estadísticas del Curso"** que abra un resumen modal: Total de estudiantes, % de aprobación, % de reprobación y promedio grupal.

---

### 🧪 FASE 5: Pruebas Unitarias y Validación (JUnit 5)

Actualizar y asegurar la ejecución de los tests obligatorios de `distribucion.MD`:
- [x] `testCalcularPromedioFinalAprobado()`: notas `4.5` y `3.5` $\ge 3.0$.
- [x] `testCalcularPromedioFinalReprobado()`: notas `2.0` y `2.5` $< 3.0$.
- [x] `testPrecisionDecimalBigDecimal()`: control de redondeo `RoundingMode.HALF_UP` a 2 decimales.
- [ ] `testRegistrarCalificacionRangoValido()`: validar aceptación en [0.0 - 5.0].
- [ ] `testRegistrarCalificacionRangoInvalido()`: validar que lance `IllegalArgumentException` con nota $> 5.0$ o $< 0.0$.
- [ ] `testTransicionEstadoMatriculaAutomatico()`: verificar que la matrícula cambie a `APROBADA` o `REPROBADA` tras calificar.

---

## 🛠️ 3. Otros Cambios y Mejoras Identificadas

1. **Enrutamiento en `VistaLogin.java`**:
   - Modificar `VistaLogin` para que cuando ingrese un usuario con rol `PROFESOR`, no abra `VistaAcademica` sino directamente su nueva `VistaProfesorDashboard(usuario)`.
2. **DTO para Desacoplamiento de Vista**:
   - Crear una clase liviana `EstudianteCursoDTO` en `com.uniajc.modelo` para transportar los datos consolidados que necesita la tabla del profesor sin sobrecargar los modelos individuales.
3. **Integración con Procedimientos Almacenados**:
   - Asegurar que si la base de datos Neon soporta los SPs se usen por defecto, manteniendo un fallback a SQL directo para garantizar que la app nunca falle si los SPs no han sido desplegados en el entorno.

---

## 📋 4. Checklist de Entregables del Integrante 3

- [ ] Script SQL completo: `procedimientos_almacenados.sql`.
- [ ] Refactorización de tipos `String idMatricula` en `Calificacion.java` e `ICalificacionDAO.java`.
- [ ] Implementación de llamada a Procedimiento Almacenado en `CalificacionDAOImpl.java`.
- [ ] Métodos de filtrado por profesor en `ControladorNotas.java`.
- [ ] Rediseño ergonómico y visual de `VistaProfesorDashboard.java`.
- [ ] Redirección en `VistaLogin.java` hacia `VistaProfesorDashboard`.
- [ ] Ejecución de suite de tests en verde con `mvn clean test`.

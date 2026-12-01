# Especificación de Requisitos de Software: Academiall
### Sistema de Gestión Académica Universitaria (UNIAJC)
**Integrantes:** William Villa, Alejandro Ibarra, Juan Pablo Rubiano  
**Fecha:** Noviembre 2026  
**Versión:** 1.0

---

## 📌 1. Introducción y Alcance
El sistema **Academiall** es una plataforma de gestión académica orientada a simplificar y automatizar los procesos de autenticación, control de accesos, administración de usuarios, oferta académica, matrículas y registro de calificaciones con persistencia centralizada en base de datos PostgreSQL (Neon Tech) y arquitectura por capas (MVC + DAO).

---

## ⚙️ 2. Requisitos Funcionales (RF)

Los requisitos funcionales definen los servicios, funcionalidades y flujos de negocio que el software debe proveer a los distintos tipos de actores (**Administrador**, **Profesor**, **Estudiante**).

### 🔐 Módulo 1: Seguridad, Autenticación y Perfiles de Acceso (Integrante 1)
| Código | Requisito Funcional | Descripción Detallada | Actores |
| :--- | :--- | :--- | :--- |
| **RF-01** | **Autenticación en el Sistema** | El sistema debe permitir iniciar sesión ingresando un correo institucional y una contraseña válida. | Administrador, Profesor, Estudiante |
| **RF-02** | **Validación de Estado del Usuario** | El sistema debe restringir el acceso impidiendo el ingreso a usuarios cuyo estado sea `BLOQUEADO` o `INACTIVO`, notificando el motivo en pantalla. | Todos |
| **RF-03** | **Enrutamiento Dinámico por Rol** | Al autenticarse correctamente, el sistema debe redirigir de forma automática a la vista correspondiente según el rol (`ADMINISTRADOR`, `PROFESOR`, `ESTUDIANTE`). | Todos |
| **RF-04** | **Gestión Global de Usuarios (CRUD)** | El administrador debe poder crear, visualizar, listar y modificar los datos de los usuarios (nombres, apellidos, correo, teléfono, rol y estado). | Administrador |
| **RF-05** | **Control de Estados de Usuario** | El administrador debe poder cambiar el estado de un usuario entre `ACTIVO`, `INACTIVO` y `BLOQUEADO`. | Administrador |
| **RF-06** | **Reportes Globales de Usuarios** | El sistema debe generar y presentar resúmenes estadísticos con el total de usuarios clasificados por rol y por estado operativo. | Administrador |
| **RF-07** | **Persistencia de Perfiles Específicos** | Al registrar o editar usuarios, el sistema debe almacenar automáticamente los campos específicos según el tipo de entidad (nivel de acceso y departamento para administradores; código y especialidad para profesores; código, programa y semestre para estudiantes). | Administrador |

---

### 📚 Módulo 2: Gestión Académica, Materias y Matrículas (Integrante 2)
| Código | Requisito Funcional | Descripción Detallada | Actores |
| :--- | :--- | :--- | :--- |
| **RF-08** | **Consulta de Oferta Académica** | El sistema debe consultar y listar todas las materias activas registradas en la base de datos, indicando código, nombre, créditos y semestre. | Estudiante, Profesor, Administrador |
| **RF-09** | **Inscripción y Matrícula de Asignaturas** | El estudiante debe poder seleccionar una asignatura de la oferta académica y formalizar su matrícula en el sistema. | Estudiante |
| **RF-10** | **Prevención de Matrículas Duplicadas** | El sistema debe impedir que un estudiante inscriba una asignatura en la que ya posea una matrícula activa o en estado `INSCRITA`. | Estudiante, Sistema |
| **RF-11** | **Registro Inicial de Matrícula** | Toda nueva matrícula debe crearse con fecha de registro (`LocalDate.now()`) y asignarse con el estado inicial `INSCRITA`. | Sistema |
| **RF-12** | **Consulta de Materias Inscritas** | El estudiante debe poder visualizar su lista personal de materias matriculadas con sus respectivos estados académicos. | Estudiante |
| **RF-13** | **Asignación Docente a Materias** | El sistema debe permitir asociar cada materia a un docente específico mediante su identificador/código de profesor. | Administrador |
| **RF-14** | **Cancelación de Matrícula** | El sistema debe permitir la cancelación de una matrícula registrada, actualizando su estado a `CANCELADA`. | Estudiante, Administrador |

---

### 📝 Módulo 3: Calificaciones, Evaluaciones y Cierre Académico (Integrante 3)
| Código | Requisito Funcional | Descripción Detallada | Actores |
| :--- | :--- | :--- | :--- |
| **RF-15** | **Listado de Estudiantes por Curso** | El docente debe poder visualizar la lista de estudiantes inscritos en las asignaturas asignadas a su perfil. | Profesor |
| **RF-16** | **Digitación de Notas Parciales** | El docente debe poder ingresar y editar las notas del Parcial 1 (`notaParcial1`) y Parcial 2 (`notaParcial2`) para cada matrícula. | Profesor |
| **RF-17** | **Validación de Rango de Notas** | El sistema debe validar obligatoriamente que toda calificación ingresada se encuentre en el rango decimal de 0.0 a 5.0, rechazando valores fuera del intervalo. | Profesor, Sistema |
| **RF-18** | **Cálculo Automático de Nota Final** | El sistema debe calcular de manera automática el promedio o nota final a partir de los parciales registrados. | Sistema |
| **RF-19** | **Determinación de Aprobación/Reprobación** | Si la nota definitiva es $\ge 3.0$, la matrícula debe actualizarse a estado `APROBADA`; si es $< 3.0$, pasará a estado `REPROBADA`. | Sistema |
| **RF-20** | **Observaciones Docentes** | El profesor debe poder agregar anotaciones cualitativas u observaciones sobre el rendimiento del alumno en la materia. | Profesor |
| **RF-21** | **Consulta de Historial y Boleta de Calificaciones** | El estudiante debe poder consultar sus calificaciones parciales, nota final, observaciones y el estado definitivo de cada materia cursada. | Estudiante |

---

## 🛡️ 3. Requisitos No Funcionales (RNF)

Los requisitos no funcionales establecen las propiedades de calidad, rendimiento, seguridad, confiabilidad y restricciones técnicas que debe cumplir la solución.

### 🔒 3.1. Seguridad e Integridad
| Código | Requisito No Funcional | Descripción Detallada |
| :--- | :--- | :--- |
| **RNF-01** | **Cifrado en Tránsito (SSL/TLS)** | La conexión entre la aplicación y el clúster de Neon Tech debe realizarse mediante canal seguro con protocolo SSL (`sslmode=require`) y enlace obligatorio (`channel_binding=require`). |
| **RNF-02** | **Protección de Credenciales** | Los campos de entrada para contraseñas deben estar ocultos en la interfaz mediante componentes seguros (`JPasswordField`). |
| **RNF-03** | **Prevención de Inyecciones SQL** | Toda consulta y operación de persistencia debe implementarse estrictamente mediante `PreparedStatement` parametrizado. |
| **RNF-04** | **Atomicidad e Integridad Transaccional** | Las operaciones que involucren múltiples tablas (por ejemplo: insertar usuario y su perfil en tabla hija) deben ejecutarse bajo transacciones ACID (`setAutoCommit(false)`, `commit()` y `rollback()`). |

### ⚡ 3.2. Rendimiento y Concurrencia
| Código | Requisito No Funcional | Descripción Detallada |
| :--- | :--- | :--- |
| **RNF-05** | **Tiempo de Respuesta de Autenticación** | El proceso de validación de credenciales y carga de la vista correspondiente debe ejecutarse en menos de 2 segundos bajo condiciones normales de red. |
| **RNF-06** | **Patrón Singleton para Conexiones** | La gestión de conexiones JDBC a la base de datos debe centralizarse en una única instancia reutilizable mediante el patrón Singleton (`ConexionBD`). |

### 📐 3.3. Arquitectura y Mantenibilidad
| Código | Requisito No Funcional | Descripción Detallada |
| :--- | :--- | :--- |
| **RNF-07** | **Arquitectura en Capas (MVC + DAO)** | El código debe estructurarse desacoplando la capa de presentación (`view`), controladores (`controller`), lógica de persistencia (`dao` e `impl`), utilidades (`util`) y modelo de dominio (`model`). |
| **RNF-08** | **Principio de Inversión de Dependencias (SOLID)** | Los controladores deben comunicarse con la capa de datos exclusivamente a través de interfaces Java (`IUsuarioDAO`, `IMateriaDAO`, `IMatriculaDAO`, `ICalificacionDAO`). |
| **RNF-09** | **Precisión de Cálculos Numéricos** | El registro y cálculo de calificaciones debe implementarse utilizando tipos exactos (`BigDecimal` en Java y `NUMERIC(4,2)` en PostgreSQL) para evitar pérdida de precisión de punto flotante. |
| **RNF-10** | **Tipado Fuerte para Fechas** | El almacenamiento y tratamiento de fechas de matrícula debe realizarse con la API de fecha moderna de Java (`java.time.LocalDate`) y tipos `DATE` de SQL. |

### 🖥️ 3.4. Usabilidad e Interfaz Gráfica
| Código | Requisito No Funcional | Descripción Detallada |
| :--- | :--- | :--- |
| **RNF-11** | **Feedback Claro al Usuario** | El sistema debe mostrar mensajes claros y no intrusivos ante errores de validación, campos vacíos o duplicación de llaves primarias sin pérdida de datos en formularios. |
| **RNF-12** | **Compatibilidad Multiplataforma** | La interfaz desarrollada con Java Swing debe ser compatible y renderizarse de forma homogénea en sistemas operativos Windows, macOS y Linux con Java 17+. |

### 🧪 3.5. Confiabilidad y Calidad de Pruebas
| Código | Requisito No Funcional | Descripción Detallada |
| :--- | :--- | :--- |
| **RNF-13** | **Validación mediante Pruebas Unitarias** | La lógica crítica de negocio (cálculo de notas, rangos, login, transiciones de estado) debe estar cubierta por suites de pruebas automáticas en **JUnit 5**. |
| **RNF-14** | **Tolerancia a Fallos en Conexión** | Si la base de datos no está disponible, el sistema debe capturar las excepciones SQL sin provocar el cierre abrupto (`crash`) de la aplicación de escritorio. |

---

## 📊 4. Matriz de Trazabilidad: Requisitos vs Integrantes

| Módulo / Alcance | Requisitos Funcionales | Requisitos No Funcionales Clave | Responsable Asignado |
| :--- | :--- | :--- | :--- |
| **Seguridad, Login y Administración** | RF-01 al RF-07 | RNF-01, RNF-02, RNF-03, RNF-04, RNF-06, RNF-11 | **Alejandro Ibarra** |
| **Académico, Materias y Matrículas** | RF-08 al RF-14 | RNF-07, RNF-08, RNF-10, RNF-12 | **William Villa** |
| **Docente, Calificaciones y Reportes** | RF-15 al RF-21 | RNF-08, RNF-09, RNF-13, RNF-14 | **Juan Pablo Rubiano** |


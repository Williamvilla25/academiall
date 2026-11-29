package com.uniajc.controlador;

import java.util.List;
import java.util.Objects;

import com.uniajc.dao.IMateriaDAO;
import com.uniajc.dao.IMatriculaDAO;
import com.uniajc.dao.MatriculaDAOImpl;
import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;

public class ControladorAcademico {

    private static final int CUPO_MAXIMO_POR_DEFECTO = 30;

    private final IMateriaDAO materiaDAO;
    private final IMatriculaDAO matriculaDAO;

    public ControladorAcademico(IMateriaDAO materiaDAO, IMatriculaDAO matriculaDAO) {
        this.materiaDAO = Objects.requireNonNull(materiaDAO, "El DAO de materia no puede ser nulo.");
        this.matriculaDAO = Objects.requireNonNull(matriculaDAO, "El DAO de matrícula no puede ser nulo.");
    }

    public boolean matricularMateria(String idMatricula, String codigoEstudiantil, Materia materia) {
        if (idMatricula == null || idMatricula.isBlank()
                || codigoEstudiantil == null || codigoEstudiantil.isBlank()
                || materia == null || materia.getCodigoMateria() == null || materia.getCodigoMateria().isBlank()) {
            System.out.println("Error: Datos de matrícula o materia incompletos.");
            return false;
        }

        String codigoMateria = materia.getCodigoMateria().trim();
        List<Matricula> matriculasEstudiante = matriculaDAO.listarPorEstudiante(codigoEstudiantil.trim());

        // 1. Evitar duplicados en estado INSCRITA
        for (Matricula m : matriculasEstudiante) {
            if (m.getMateria() != null
                    && codigoMateria.equalsIgnoreCase(m.getMateria().getCodigoMateria())
                    && m.getEstado() == EstadoMatricula.INSCRITA) {
                System.out.println("Error: El estudiante ya está matriculado en esta materia.");
                return false;
            }
        }

        // 2. Validar prerrequisitos si aplica
        if (!cumplePrerrequisitos(codigoEstudiantil.trim(), materia, matriculasEstudiante)) {
            System.out.println("Error: El estudiante no cumple con los prerrequisitos de " + codigoMateria + ".");
            return false;
        }

        // 3. Validar cupo disponible
        if (!tieneCupoDisponible(materia)) {
            System.out.println("Error: No hay cupos disponibles en la materia " + codigoMateria + ".");
            return false;
        }

        // 4. Registrar matrícula (usando SP si el DAO es MatriculaDAOImpl)
        Matricula nuevaMatricula = new Matricula(idMatricula.trim(), codigoEstudiantil.trim(), materia);
        if (matriculaDAO instanceof MatriculaDAOImpl daoImpl) {
            try {
                return daoImpl.inscribirConSP(nuevaMatricula);
            } catch (RuntimeException e) {
                System.out.println("Error al matricular: " + e.getMessage());
                return false;
            }
        }

        return matriculaDAO.guardar(nuevaMatricula);
    }

    public boolean cancelarMatricula(String idMatricula) {
        if (idMatricula == null || idMatricula.isBlank()) {
            System.out.println("Error: El ID de matrícula es obligatorio para cancelar.");
            return false;
        }

        String idLimpio = idMatricula.trim();
        Matricula actual = matriculaDAO.buscarPorId(idLimpio);
        if (actual == null) {
            System.out.println("Error: No se encontró la matrícula con ID " + idLimpio + ".");
            return false;
        }

        if (actual.getEstado() == EstadoMatricula.CANCELADA) {
            System.out.println("Error: La matrícula " + idLimpio + " ya está cancelada.");
            return false;
        }

        if (matriculaDAO instanceof MatriculaDAOImpl daoImpl) {
            try {
                return daoImpl.cancelarMatriculaConSP(idLimpio);
            } catch (RuntimeException e) {
                System.out.println("Error al cancelar matrícula: " + e.getMessage());
                return false;
            }
        }

        return matriculaDAO.actualizarEstado(idLimpio, EstadoMatricula.CANCELADA);
    }

    public List<Materia> obtenerTodasLasMaterias() {
        return materiaDAO.listarTodas();
    }

    public List<Matricula> obtenerMateriasEstudiante(String codigoEstudiantil) {
        return matriculaDAO.listarPorEstudiante(codigoEstudiantil);
    }

    private boolean cumplePrerrequisitos(String codigoEstudiantil, Materia materia, List<Matricula> historial) {
        // Si tu clase Materia tiene prerrequisito (por ejemplo materia.getPrerrequisito() o getCodigoPrerrequisito()),
        // descomenta y ajusta el nombre del getter:
        // String prereq = materia.getPrerrequisito();
        // if (prereq != null && !prereq.isBlank()) {
        //     return historial.stream().anyMatch(m -> m.getMateria() != null
        //             && prereq.trim().equalsIgnoreCase(m.getMateria().getCodigoMateria())
        //             && m.getEstado() != EstadoMatricula.CANCELADA);
        // }
        return true;
    }

    private boolean tieneCupoDisponible(Materia materia) {
        int cupoMaximo = CUPO_MAXIMO_POR_DEFECTO;
        int inscritosActivos = contarInscritosActivos(materia.getCodigoMateria());
        return inscritosActivos < cupoMaximo;
    }

    private int contarInscritosActivos(String codigoMateria) {
        List<Materia> materias = materiaDAO.listarTodas();
        if (materias == null || materias.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (Materia mat : materias) {
            if (mat != null && codigoMateria.equalsIgnoreCase(mat.getCodigoMateria())) {
                // Si tu clase Materia o DAO ya expone inscritos actuales, puedes retornarlo aquí.
                break;
            }
        }
        return total;
    }
}
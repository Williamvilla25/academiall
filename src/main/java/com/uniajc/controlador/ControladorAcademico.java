package com.uniajc.controlador;

import java.util.List;
import java.util.Objects;

import com.uniajc.dao.IMateriaDAO;
import com.uniajc.dao.IMatriculaDAO;
import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;

public class ControladorAcademico {

    private static final int CUPO_MAXIMO_POR_DEFECTO = 30;

    private final IMateriaDAO materiaDAO;
    private final IMatriculaDAO matriculaDAO;
    private String ultimoError;

    public ControladorAcademico(IMateriaDAO materiaDAO, IMatriculaDAO matriculaDAO) {
        this.materiaDAO = Objects.requireNonNull(materiaDAO, "El DAO de materia no puede ser nulo.");
        this.matriculaDAO = Objects.requireNonNull(matriculaDAO, "El DAO de matrícula no puede ser nulo.");
    }

    public String getUltimoError() {
        return ultimoError;
    }

    public boolean matricularMateria(String idMatricula, String codigoEstudiantil, Materia materia) {
        ultimoError = null;
        if (idMatricula == null || idMatricula.isBlank()
                || codigoEstudiantil == null || codigoEstudiantil.isBlank()
                || materia == null || materia.getCodigoMateria() == null || materia.getCodigoMateria().isBlank()) {
            ultimoError = "Datos de matrícula, estudiante o materia incompletos.";
            System.out.println("Error: " + ultimoError);
            return false;
        }

        String codigoMateria = materia.getCodigoMateria().trim();
        List<Matricula> matriculasEstudiante = matriculaDAO.listarPorEstudiante(codigoEstudiantil.trim());

        // 1. Evitar duplicados en estado INSCRITA
        for (Matricula m : matriculasEstudiante) {
            if (m.getMateria() != null
                    && codigoMateria.equalsIgnoreCase(m.getMateria().getCodigoMateria())
                    && m.getEstado() == EstadoMatricula.INSCRITA) {
                ultimoError = "Ya estás matriculado en '" + materia.getNombreMateria() + "' (" + codigoMateria + ").";
                System.out.println("Error: El estudiante ya está matriculado en esta materia.");
                return false;
            }
        }

        // 2. Validar prerrequisitos si aplica
        if (!cumplePrerrequisitos(codigoEstudiantil.trim(), materia, matriculasEstudiante)) {
            ultimoError = "No cumples con los prerrequisitos requeridos para cursar " + codigoMateria + ".";
            System.out.println("Error: " + ultimoError);
            return false;
        }

        // 3. Validar cupo disponible
        if (!tieneCupoDisponible(materia)) {
            ultimoError = "No hay cupos disponibles en la asignatura " + codigoMateria + ".";
            System.out.println("Error: " + ultimoError);
            return false;
        }

        // 4. Registrar matrícula a través de la interfaz DAO
        Matricula nuevaMatricula = new Matricula(idMatricula.trim(), codigoEstudiantil.trim(), materia);
        boolean ok = matriculaDAO.guardar(nuevaMatricula);
        if (!ok) {
            String detalleDao = matriculaDAO.getUltimoError();
            ultimoError = (detalleDao != null && !detalleDao.isBlank())
                    ? detalleDao
                    : "No se pudo guardar la matrícula en la base de datos.";
        }
        return ok;
    }

    public boolean cancelarMatricula(String idMatricula) {
        ultimoError = null;
        if (idMatricula == null || idMatricula.isBlank()) {
            ultimoError = "El ID de matrícula es obligatorio para cancelar.";
            System.out.println("Error: " + ultimoError);
            return false;
        }

        String idLimpio = idMatricula.trim();
        Matricula actual = matriculaDAO.buscarPorId(idLimpio);
        if (actual == null) {
            ultimoError = "No se encontró ninguna matrícula con el código " + idLimpio + ".";
            System.out.println("Error: " + ultimoError);
            return false;
        }

        if (actual.getEstado() == EstadoMatricula.CANCELADA) {
            ultimoError = "La matrícula " + idLimpio + " ya se encuentra en estado CANCELADA.";
            System.out.println("Error: La matrícula " + idLimpio + " ya está cancelada.");
            return false;
        }

        boolean ok = matriculaDAO.actualizarEstado(idLimpio, EstadoMatricula.CANCELADA);
        if (!ok) {
            String detalleDao = matriculaDAO.getUltimoError();
            ultimoError = (detalleDao != null && !detalleDao.isBlank())
                    ? detalleDao
                    : "No se pudo actualizar el estado de la matrícula en la base de datos.";
        }
        return ok;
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
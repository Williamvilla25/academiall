package com.uniajc.model;

import com.uniajc.controlador.ControladorNotas;
import com.uniajc.modelo.Calificacion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CalificacionTest {

    private ControladorNotas controladorNotas;

    @BeforeEach
    void setUp() {
        controladorNotas = new ControladorNotas(null, null);
    }

    @Test
    void deberiaCalcularPromedioConRedondeoHalfUp() {
        BigDecimal promedio = controladorNotas.calcularPromedio(
                new BigDecimal("3.25"),
                new BigDecimal("3.30"));
        assertEquals(new BigDecimal("3.28"), promedio);
    }

    @Test
    void deberiaCalcularNotaFinalAlCrearCalificacion() {
        Calificacion calificacion = new Calificacion(
                "MAT-101",
                new BigDecimal("4.0"),
                new BigDecimal("3.5"),
                "Buen desempeño");

        assertEquals("MAT-101", calificacion.getIdMatricula());
        assertEquals(new BigDecimal("3.75"), calificacion.getNotaFinal());
        assertTrue(controladorNotas.esAprobado(calificacion.getNotaFinal()));
    }

    @Test
    void deberiaRecalcularNotaFinalAlActualizarParciales() {
        Calificacion calificacion = new Calificacion(
                "MAT-102",
                new BigDecimal("2.0"),
                new BigDecimal("2.5"),
                null);
        assertFalse(controladorNotas.esAprobado(calificacion.getNotaFinal()));

        calificacion.setNotaParcial2(new BigDecimal("4.5"));
        assertEquals(new BigDecimal("3.25"), calificacion.getNotaFinal());
        assertTrue(controladorNotas.esAprobado(calificacion.getNotaFinal()));
    }

    @Test
    void deberiaEvaluarAprobacionEnElLimiteDeTres() {
        assertTrue(controladorNotas.esAprobado(new BigDecimal("3.00")));
        assertFalse(controladorNotas.esAprobado(new BigDecimal("2.99")));
        assertFalse(controladorNotas.esAprobado(null));
    }

    @Test
    void deberiaRechazarNotasFueraDeRangoONulas() {
        assertThrows(IllegalArgumentException.class,
                () -> Calificacion.validarRangoNota(new BigDecimal("-0.1")));
        assertThrows(IllegalArgumentException.class,
                () -> Calificacion.validarRangoNota(new BigDecimal("5.1")));
        assertThrows(IllegalArgumentException.class,
                () -> Calificacion.validarRangoNota(null));
    }
}
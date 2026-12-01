package com.uniajc.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Calificacion {
    private BigDecimal idCalificacion;
    private String idMatricula;
    private BigDecimal notaParcial1;
    private BigDecimal notaParcial2;
    private BigDecimal notaFinal;
    private String observaciones;

    private static final BigDecimal MIN_NOTA = BigDecimal.ZERO;
    private static final BigDecimal MAX_NOTA = new BigDecimal("5.0");
    private static final BigDecimal DOS = new BigDecimal("2");

    public Calificacion() {
    }

    public Calificacion(String idMatricula, BigDecimal notaParcial1, BigDecimal notaParcial2, String observaciones) {
        this.idMatricula = idMatricula;
        setNotaParcial1(notaParcial1);
        setNotaParcial2(notaParcial2);
        this.observaciones = observaciones;
        recalcularNotaFinal();
    }

    public static void validarRangoNota(BigDecimal nota) {
        if (nota == null || nota.compareTo(MIN_NOTA) < 0 || nota.compareTo(MAX_NOTA) > 0) {
            throw new IllegalArgumentException(
                    "La nota debe estar entre 0.0 y 5.0. Valor recibido: " + nota);
        }
    }

    public static BigDecimal calcularPromedio(BigDecimal p1, BigDecimal p2) {
        validarRangoNota(p1);
        validarRangoNota(p2);
        return p1.add(p2).divide(DOS, 2, RoundingMode.HALF_UP);
    }

    public void recalcularNotaFinal() {
        if (this.notaParcial1 != null && this.notaParcial2 != null) {
            this.notaFinal = calcularPromedio(this.notaParcial1, this.notaParcial2);
        }
    }

    public BigDecimal getIdCalificacion() {
        return idCalificacion;
    }

    public void setIdCalificacion(BigDecimal idCalificacion) {
        this.idCalificacion = idCalificacion;
    }

    public String getIdMatricula() {
        return idMatricula;
    }

    public void setIdMatricula(String idMatricula) {
        this.idMatricula = idMatricula;
    }

    public BigDecimal getNotaParcial1() {
        return notaParcial1;
    }

    public void setNotaParcial1(BigDecimal notaParcial1) {
        validarRangoNota(notaParcial1);
        this.notaParcial1 = notaParcial1;
        recalcularNotaFinal();
    }

    public BigDecimal getNotaParcial2() {
        return notaParcial2;
    }

    public void setNotaParcial2(BigDecimal notaParcial2) {
        validarRangoNota(notaParcial2);
        this.notaParcial2 = notaParcial2;
        recalcularNotaFinal();
    }

    public BigDecimal getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(BigDecimal notaFinal) {
        this.notaFinal = notaFinal;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
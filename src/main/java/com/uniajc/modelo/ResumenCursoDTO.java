package com.uniajc.modelo;

import java.math.BigDecimal;

public class ResumenCursoDTO {
    private long totalAlumnos;
    private long aprobados;
    private long reprobados;
    private BigDecimal promedioGeneral;

    public long getTotalAlumnos() {
        return totalAlumnos;
    }

    public void setTotalAlumnos(long totalAlumnos) {
        this.totalAlumnos = totalAlumnos;
    }

    public long getAprobados() {
        return aprobados;
    }

    public void setAprobados(long aprobados) {
        this.aprobados = aprobados;
    }

    public long getReprobados() {
        return reprobados;
    }

    public void setReprobados(long reprobados) {
        this.reprobados = reprobados;
    }

    public BigDecimal getPromedioGeneral() {
        return promedioGeneral;
    }

    public void setPromedioGeneral(BigDecimal promedioGeneral) {
        this.promedioGeneral = promedioGeneral;
    }

    public double getPorcentajeAprobados() {
        return totalAlumnos == 0 ? 0.0 : (aprobados * 100.0) / totalAlumnos;
    }

    public double getPorcentajeReprobados() {
        return totalAlumnos == 0 ? 0.0 : (reprobados * 100.0) / totalAlumnos;
    }
}
package com.uniajc.modelo;

public class ReporteGlobalDTO {
    private long totalUsuarios;
    private long totalActivos;
    private long totalInactivos;
    private long totalBloqueados;
    private long totalAdministradores;
    private long totalProfesores;
    private long totalEstudiantes;

    public ReporteGlobalDTO() {}

    public ReporteGlobalDTO(long totalUsuarios, long totalActivos, long totalInactivos, long totalBloqueados,
                            long totalAdministradores, long totalProfesores, long totalEstudiantes) {
        this.totalUsuarios = totalUsuarios;
        this.totalActivos = totalActivos;
        this.totalInactivos = totalInactivos;
        this.totalBloqueados = totalBloqueados;
        this.totalAdministradores = totalAdministradores;
        this.totalProfesores = totalProfesores;
        this.totalEstudiantes = totalEstudiantes;
    }

    public long getTotalUsuarios() { return totalUsuarios; }
    public void setTotalUsuarios(long totalUsuarios) { this.totalUsuarios = totalUsuarios; }

    public long getTotalActivos() { return totalActivos; }
    public void setTotalActivos(long totalActivos) { this.totalActivos = totalActivos; }

    public long getTotalInactivos() { return totalInactivos; }
    public void setTotalInactivos(long totalInactivos) { this.totalInactivos = totalInactivos; }

    public long getTotalBloqueados() { return totalBloqueados; }
    public void setTotalBloqueados(long totalBloqueados) { this.totalBloqueados = totalBloqueados; }

    public long getTotalAdministradores() { return totalAdministradores; }
    public void setTotalAdministradores(long totalAdministradores) { this.totalAdministradores = totalAdministradores; }

    public long getTotalProfesores() { return totalProfesores; }
    public void setTotalProfesores(long totalProfesores) { this.totalProfesores = totalProfesores; }

    public long getTotalEstudiantes() { return totalEstudiantes; }
    public void setTotalEstudiantes(long totalEstudiantes) { this.totalEstudiantes = totalEstudiantes; }
}

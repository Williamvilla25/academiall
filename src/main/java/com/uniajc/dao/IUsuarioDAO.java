package com.uniajc.dao;

import com.uniajc.modelo.ReporteGlobalDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;

import java.util.List;

public interface IUsuarioDAO {
    Usuario buscarPorCorreo(String correo);
    Usuario buscarPorId(String idUsuario);
    Usuario autenticar(String correo, String contrasena);
    boolean insertar(Usuario usuario);
    boolean actualizar(Usuario usuario);
    boolean actualizarEstado(String idUsuario, EstadoUsuario estado);
    List<Usuario> listarTodos();

    // Métodos avanzados agregados para Entrega 3 (Procedimientos Almacenados y Métricas)
    boolean crearUsuarioConSP(Usuario usuario, String extra1, String extra2, Integer semestre);
    boolean cambiarEstadoConSP(String idUsuario, EstadoUsuario nuevoEstado);
    ReporteGlobalDTO obtenerReporteMetricasGlobales();
}

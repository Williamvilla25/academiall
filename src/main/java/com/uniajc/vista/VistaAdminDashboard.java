package com.uniajc.vista;

import com.uniajc.dao.IMateriaDAO;
import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.MateriaDAOImpl;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.Administrador;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.ReporteGlobalDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class VistaAdminDashboard extends JFrame {
    private final IUsuarioDAO usuarioDAO;
    private final IMateriaDAO materiaDAO;
    private final Usuario usuarioActual;

    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtFiltro;

    private JTable tablaMaterias;
    private DefaultTableModel modeloMaterias;

    private JLabel lblKpiTotal;
    private JLabel lblKpiActivos;
    private JLabel lblKpiAdmins;
    private JLabel lblKpiProfes;
    private JLabel lblKpiEstudiantes;

    private List<Usuario> listaCompleta = new ArrayList<>();
    private List<Materia> listaMaterias = new ArrayList<>();

    public VistaAdminDashboard(IUsuarioDAO usuarioDAO, Usuario usuarioActual) {
        this(usuarioDAO, new MateriaDAOImpl(), usuarioActual);
    }

    public VistaAdminDashboard(IUsuarioDAO usuarioDAO, IMateriaDAO materiaDAO, Usuario usuarioActual) {
        this.usuarioDAO = usuarioDAO;
        this.materiaDAO = materiaDAO;
        this.usuarioActual = usuarioActual;
        inicializarUI();
        cargarDatos();
    }

    private void inicializarUI() {
        String adminNombre = usuarioActual != null ? usuarioActual.getNombreCompleto() : "Administrador";
        setTitle("Academiall — Panel de Control Administrativo (" + adminNombre + ")");
        setSize(980, 660);
        setMinimumSize(new Dimension(840, 540));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(EstiloUI.COLOR_FONDO);

        JPanel panelContenedor = new JPanel(new BorderLayout(14, 14));
        panelContenedor.setBackground(EstiloUI.COLOR_FONDO);
        panelContenedor.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(EstiloUI.COLOR_FONDO);
        panelNorte.add(EstiloUI.crearCabecera(
                "Gestión Centralizada de Usuarios, Materias y Auditoría",
                "Sesión activa: " + adminNombre + " | Perfil: ADMINISTRADOR",
                this
        ), BorderLayout.NORTH);
        panelNorte.add(crearPanelKpi(), BorderLayout.SOUTH);
        panelContenedor.add(panelNorte, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.setBackground(Color.WHITE);
        pestanas.addTab("Gestión de Usuarios", crearPanelUsuarios());
        pestanas.addTab("Materias y Asignación Docente", crearPanelMaterias());
        panelContenedor.add(pestanas, BorderLayout.CENTER);

        add(panelContenedor);
    }

    private Component crearPanelUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(EstiloUI.COLOR_FONDO);

        JPanel panelCentro = EstiloUI.crearCard(new BorderLayout(8, 8), 12);
        panelCentro.add(crearBarraBusqueda(), BorderLayout.NORTH);
        panelCentro.add(crearTablaUsuarios(), BorderLayout.CENTER);

        panel.add(panelCentro, BorderLayout.CENTER);
        panel.add(crearPanelAccionesUsuarios(), BorderLayout.SOUTH);
        return panel;
    }

    private Component crearPanelMaterias() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(EstiloUI.COLOR_FONDO);

        JPanel cardTabla = EstiloUI.crearCard(new BorderLayout(8, 8), 12);
        String[] cols = {"Código", "Nombre de la Asignatura", "Créditos", "Semestre", "ID Profesor Asignado", "Cupos Disp."};
        modeloMaterias = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaMaterias = new JTable(modeloMaterias);
        EstiloUI.estilizarTabla(tablaMaterias, -1);
        cardTabla.add(new JScrollPane(tablaMaterias), BorderLayout.CENTER);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraAcciones.setBackground(EstiloUI.COLOR_FONDO);

        JButton btnRefrescarMat = EstiloUI.crearBotonSecundario("Actualizar Materias");
        btnRefrescarMat.addActionListener(e -> cargarMaterias());

        JButton btnAsignarProf = EstiloUI.crearBotonSecundario("Asignar Profesor");
        btnAsignarProf.addActionListener(e -> asignarProfesorAMateriaSeleccionada());

        JButton btnNuevaMateria = EstiloUI.crearBotonPrimario("+ Nueva Materia");
        btnNuevaMateria.addActionListener(e -> abrirDialogoNuevaMateria());

        barraAcciones.add(btnRefrescarMat);
        barraAcciones.add(btnAsignarProf);
        barraAcciones.add(btnNuevaMateria);

        panel.add(cardTabla, BorderLayout.CENTER);
        panel.add(barraAcciones, BorderLayout.SOUTH);
        return panel;
    }

    private Component crearPanelKpi() {
        JPanel panelKpi = new JPanel(new GridLayout(1, 5, 10, 10));
        panelKpi.setBackground(EstiloUI.COLOR_FONDO);

        lblKpiTotal = new JLabel("0", SwingConstants.CENTER);
        lblKpiActivos = new JLabel("0", SwingConstants.CENTER);
        lblKpiAdmins = new JLabel("0", SwingConstants.CENTER);
        lblKpiProfes = new JLabel("0", SwingConstants.CENTER);
        lblKpiEstudiantes = new JLabel("0", SwingConstants.CENTER);

        panelKpi.add(crearTarjetaKpi("TOTAL USUARIOS", lblKpiTotal, new Color(30, 41, 59)));
        panelKpi.add(crearTarjetaKpi("ACTIVOS EN BD", lblKpiActivos, EstiloUI.COLOR_EXITO));
        panelKpi.add(crearTarjetaKpi("ADMINISTRADORES", lblKpiAdmins, new Color(99, 102, 241)));
        panelKpi.add(crearTarjetaKpi("PROFESORES", lblKpiProfes, new Color(245, 158, 11)));
        panelKpi.add(crearTarjetaKpi("ESTUDIANTES", lblKpiEstudiantes, new Color(14, 165, 233)));

        return panelKpi;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = EstiloUI.crearCard(new BorderLayout(4, 4), 10);
        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTit.setForeground(EstiloUI.COLOR_MUTED);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValor.setForeground(colorAcento);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private Component crearBarraBusqueda() {
        JPanel barra = new JPanel(new BorderLayout(8, 8));
        barra.setBackground(Color.WHITE);

        JLabel lblBuscar = new JLabel("Buscar usuario:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBuscar.setForeground(EstiloUI.COLOR_TEXTO);

        txtFiltro = EstiloUI.crearCampoTexto();
        txtFiltro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarTabla(txtFiltro.getText().trim());
            }
        });

        JButton btnLimpiar = EstiloUI.crearBotonSecundario("Limpiar");
        btnLimpiar.addActionListener(e -> {
            txtFiltro.setText("");
            filtrarTabla("");
        });

        barra.add(lblBuscar, BorderLayout.WEST);
        barra.add(txtFiltro, BorderLayout.CENTER);
        barra.add(btnLimpiar, BorderLayout.EAST);
        return barra;
    }

    private Component crearTablaUsuarios() {
        String[] columnas = {"ID", "Nombre Completo", "Correo Institucional", "Teléfono", "Rol", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaUsuarios = new JTable(modeloTabla);
        EstiloUI.estilizarTabla(tablaUsuarios, 5);
        return new JScrollPane(tablaUsuarios);
    }

    private Component crearPanelAccionesUsuarios() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(EstiloUI.COLOR_FONDO);

        JButton btnRefrescar = EstiloUI.crearBotonSecundario("Actualizar Datos");
        btnRefrescar.addActionListener(e -> cargarDatos());

        JButton btnEditar = EstiloUI.crearBotonSecundario("Editar Usuario");
        btnEditar.addActionListener(e -> abrirDialogoEditarUsuario());

        JButton btnCambiarEstado = EstiloUI.crearBotonSecundario("Cambiar Estado (SP)");
        btnCambiarEstado.addActionListener(e -> cambiarEstadoSeleccionado());

        JButton btnReporteSP = new JButton("Métricas Avanzadas (SP)");
        btnReporteSP.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReporteSP.setBackground(EstiloUI.COLOR_PRIMARIO_SUAVE);
        btnReporteSP.setForeground(EstiloUI.COLOR_PRIMARIO_DARK);
        btnReporteSP.setFocusPainted(false);
        btnReporteSP.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReporteSP.setBorder(new EmptyBorder(8, 14, 8, 14));
        btnReporteSP.addActionListener(e -> desplegarReportesGlobales());

        JButton btnNuevo = EstiloUI.crearBotonPrimario("+ Crear Usuario (SP)");
        btnNuevo.addActionListener(e -> abrirDialogoUsuario(null));

        panel.add(btnRefrescar);
        panel.add(btnEditar);
        panel.add(btnCambiarEstado);
        panel.add(btnReporteSP);
        panel.add(btnNuevo);
        return panel;
    }

    public void cargarDatos() {
        listaCompleta = usuarioDAO.listarTodos();
        if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
            JOptionPane.showMessageDialog(this,
                    "Error al consultar la lista de usuarios:\n" + impl.getUltimoError(),
                    "Error de Conexión",
                    JOptionPane.ERROR_MESSAGE);
        }
        filtrarTabla(txtFiltro != null ? txtFiltro.getText().trim() : "");
        actualizarKpis();
        cargarMaterias();
    }

    private void cargarMaterias() {
        if (modeloMaterias == null) {
            return;
        }
        modeloMaterias.setRowCount(0);
        listaMaterias = materiaDAO.listarTodas();
        if (materiaDAO.getUltimoError() != null) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar las materias:\n" + materiaDAO.getUltimoError(),
                    "Error al Cargar Materias",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (Materia m : listaMaterias) {
            modeloMaterias.addRow(new Object[]{
                    m.getCodigoMateria(),
                    m.getNombreMateria(),
                    m.getCreditos(),
                    m.getSemestre(),
                    m.getProfesorId() != null ? m.getProfesorId() : "Sin asignar",
                    m.getCuposDisponibles() + " / " + m.getCupoMaximo()
            });
        }
    }

    private void actualizarKpis() {
        ReporteGlobalDTO rep = usuarioDAO.obtenerReporteMetricasGlobales();
        if (rep != null) {
            lblKpiTotal.setText(String.valueOf(rep.getTotalUsuarios()));
            lblKpiActivos.setText(String.valueOf(rep.getTotalActivos()));
            lblKpiAdmins.setText(String.valueOf(rep.getTotalAdministradores()));
            lblKpiProfes.setText(String.valueOf(rep.getTotalProfesores()));
            lblKpiEstudiantes.setText(String.valueOf(rep.getTotalEstudiantes()));
        }
    }

    private void filtrarTabla(String texto) {
        modeloTabla.setRowCount(0);
        String busqueda = texto.toLowerCase();

        for (Usuario u : listaCompleta) {
            boolean coincide = busqueda.isEmpty()
                    || u.getIdUsuario().toLowerCase().contains(busqueda)
                    || u.getNombreCompleto().toLowerCase().contains(busqueda)
                    || u.getCorreo().toLowerCase().contains(busqueda)
                    || (u.getRol() != null && u.getRol().name().toLowerCase().contains(busqueda));

            if (coincide) {
                modeloTabla.addRow(new Object[]{
                        u.getIdUsuario(),
                        u.getNombreCompleto(),
                        u.getCorreo(),
                        u.getTelefono(),
                        u.getRol(),
                        u.getEstado()
                });
            }
        }
    }

    private void cambiarEstadoSeleccionado() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla antes de cambiar su estado.", "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) modeloTabla.getValueAt(fila, 0);
        String nombre = (String) modeloTabla.getValueAt(fila, 1);
        EstadoUsuario estadoActual = (EstadoUsuario) modeloTabla.getValueAt(fila, 5);

        EstadoUsuario nuevoEstado = (EstadoUsuario) JOptionPane.showInputDialog(
                this,
                "Seleccione el nuevo estado para " + nombre + " (" + id + "):",
                "Cambiar Estado con Procedimiento Almacenado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                EstadoUsuario.values(),
                estadoActual
        );

        if (nuevoEstado != null && nuevoEstado != estadoActual) {
            boolean exito = usuarioDAO.actualizarEstado(id, nuevoEstado);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Estado actualizado con éxito.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarDatos();
            } else {
                String errorMsg = "No se pudo actualizar el estado del usuario.";
                if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
                    errorMsg += "\n\nMotivo: " + impl.getUltimoError();
                }
                JOptionPane.showMessageDialog(this, errorMsg, "Restricción de Seguridad", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirDialogoEditarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla para editar.", "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = (String) modeloTabla.getValueAt(fila, 0);
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "No se encontró el usuario '" + id + "' en la base de datos.", "Usuario No Encontrado", JOptionPane.ERROR_MESSAGE);
            return;
        }
        abrirDialogoUsuario(usuario);
    }

    private void abrirDialogoUsuario(Usuario existente) {
        boolean esEdicion = existente != null;
        JDialog dialog = new JDialog(this, esEdicion ? "Editar Usuario (" + existente.getIdUsuario() + ")" : "Crear Usuario con Procedimiento Almacenado", true);
        dialog.setSize(490, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panelCampos = new JPanel(new GridLayout(10, 2, 8, 8));
        panelCampos.setBorder(new EmptyBorder(16, 20, 10, 20));

        JTextField txtId = EstiloUI.crearCampoTexto();
        JTextField txtNombre = EstiloUI.crearCampoTexto();
        JTextField txtApellido = EstiloUI.crearCampoTexto();
        JTextField txtCorreo = EstiloUI.crearCampoTexto();
        JTextField txtTelefono = EstiloUI.crearCampoTexto();
        JPasswordField txtPass = new JPasswordField();
        JComboBox<RolUsuario> cbRol = new JComboBox<>(RolUsuario.values());

        JLabel lblDinamico1 = new JLabel("Nivel Acceso:");
        JTextField txtDinamico1 = EstiloUI.crearCampoTexto();
        JLabel lblDinamico2 = new JLabel("Departamento:");
        JTextField txtDinamico2 = EstiloUI.crearCampoTexto();
        JLabel lblSemestre = new JLabel("Semestre Actual:");
        JSpinner spSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));

        if (esEdicion) {
            txtId.setText(existente.getIdUsuario());
            txtId.setEditable(false);
            txtNombre.setText(existente.getNombre());
            txtApellido.setText(existente.getApellido());
            txtCorreo.setText(existente.getCorreo());
            txtCorreo.setEditable(false);
            txtTelefono.setText(existente.getTelefono());
            txtPass.setText(existente.getContrasena());
            cbRol.setSelectedItem(existente.getRol());
            cbRol.setEnabled(false);

            if (existente instanceof Administrador admin) {
                lblDinamico1.setText("Nivel Acceso:");
                txtDinamico1.setText(admin.getNivelAcceso());
                lblDinamico2.setText("Departamento:");
                txtDinamico2.setText(admin.getDepartamento());
                spSemestre.setEnabled(false);
            } else if (existente instanceof Profesor prof) {
                lblDinamico1.setText("Código Docente:");
                txtDinamico1.setText(prof.getCodigoProfesor());
                lblDinamico2.setText("Especialidad:");
                txtDinamico2.setText(prof.getEspecialidad());
                spSemestre.setEnabled(false);
            } else if (existente instanceof Estudiante est) {
                lblDinamico1.setText("Código Estudiante:");
                txtDinamico1.setText(est.getCodigoEstudiantil());
                lblDinamico2.setText("Carrera / Programa:");
                txtDinamico2.setText(est.getProgramaAcademico());
                spSemestre.setValue(Math.max(1, est.getSemestreActual()));
                spSemestre.setEnabled(true);
            }
        } else {
            txtDinamico1.setText("NIVEL_1");
            txtDinamico2.setText("Sistemas");
            spSemestre.setEnabled(false);
        }

        panelCampos.add(new JLabel("ID Usuario (*):")); panelCampos.add(txtId);
        panelCampos.add(new JLabel("Nombre (*):")); panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Apellido (*):")); panelCampos.add(txtApellido);
        panelCampos.add(new JLabel("Correo Institucional (*):")); panelCampos.add(txtCorreo);
        panelCampos.add(new JLabel("Teléfono:")); panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Contraseña (*):")); panelCampos.add(txtPass);
        panelCampos.add(new JLabel("Rol Asignado (*):")); panelCampos.add(cbRol);
        panelCampos.add(lblDinamico1); panelCampos.add(txtDinamico1);
        panelCampos.add(lblDinamico2); panelCampos.add(txtDinamico2);
        panelCampos.add(lblSemestre); panelCampos.add(spSemestre);

        cbRol.addActionListener(e -> {
            RolUsuario sel = (RolUsuario) cbRol.getSelectedItem();
            if (sel == RolUsuario.ADMINISTRADOR) {
                lblDinamico1.setText("Nivel Acceso:");
                txtDinamico1.setText("NIVEL_1");
                lblDinamico2.setText("Departamento:");
                txtDinamico2.setText("Sistemas");
                spSemestre.setEnabled(false);
            } else if (sel == RolUsuario.PROFESOR) {
                lblDinamico1.setText("Código Docente:");
                txtDinamico1.setText(txtId.getText().isEmpty() ? "PROF-01" : "PROF-" + txtId.getText().trim());
                lblDinamico2.setText("Especialidad:");
                txtDinamico2.setText("Ingeniería de Software");
                spSemestre.setEnabled(false);
            } else {
                lblDinamico1.setText("Código Estudiante:");
                txtDinamico1.setText(txtId.getText().isEmpty() ? "EST-01" : "EST-" + txtId.getText().trim());
                lblDinamico2.setText("Carrera / Programa:");
                txtDinamico2.setText("Ingeniería de Sistemas");
                spSemestre.setEnabled(true);
            }
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnGuardar = EstiloUI.crearBotonPrimario(esEdicion ? "Guardar Cambios" : "Guardar con SP");
        JButton btnCancelar = EstiloUI.crearBotonSecundario("Cancelar");

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        dialog.add(panelCampos, BorderLayout.CENTER);
        dialog.add(panelBotones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dialog.dispose());

        btnGuardar.addActionListener(e -> {
            String id = txtId.getText().trim();
            String nom = txtNombre.getText().trim();
            String ape = txtApellido.getText().trim();
            String cor = txtCorreo.getText().trim();
            String tel = txtTelefono.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();
            RolUsuario rol = (RolUsuario) cbRol.getSelectedItem();

            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El campo 'ID Usuario' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtId.requestFocus();
                return;
            }
            if (nom.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El campo 'Nombre' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtNombre.requestFocus();
                return;
            }
            if (ape.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El campo 'Apellido' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtApellido.requestFocus();
                return;
            }
            if (cor.isEmpty() || !cor.contains("@") || !cor.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Ingrese un 'Correo Institucional' válido (ejemplo: usuario@academiall.edu.co).", "Correo Inválido", JOptionPane.WARNING_MESSAGE);
                txtCorreo.requestFocus();
                return;
            }
            if (pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El campo 'Contraseña' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtPass.requestFocus();
                return;
            }

            EstadoUsuario estado = esEdicion && existente.getEstado() != null ? existente.getEstado() : EstadoUsuario.ACTIVO;
            String extra1 = txtDinamico1.getText().trim();
            String extra2 = txtDinamico2.getText().trim();
            int sem = (Integer) spSemestre.getValue();

            Usuario usuarioObj;
            switch (rol) {
                case ADMINISTRADOR:
                    usuarioObj = new Administrador(id, nom, ape, cor, tel, pass, estado, extra1.isEmpty() ? "NIVEL_1" : extra1, extra2.isEmpty() ? "General" : extra2);
                    break;
                case PROFESOR:
                    usuarioObj = new Profesor(id, nom, ape, cor, tel, pass, estado, extra2.isEmpty() ? "General" : extra2, extra1.isEmpty() ? "PROF-" + id : extra1);
                    break;
                case ESTUDIANTE:
                default:
                    usuarioObj = new Estudiante(id, nom, ape, cor, tel, pass, estado, extra1.isEmpty() ? "EST-" + id : extra1, extra2.isEmpty() ? "Ingeniería" : extra2, sem);
                    break;
            }

            boolean ok = esEdicion ? usuarioDAO.actualizar(usuarioObj) : usuarioDAO.insertar(usuarioObj);
            if (ok) {
                JOptionPane.showMessageDialog(dialog, esEdicion ? "¡Usuario actualizado correctamente!" : "¡Usuario registrado correctamente con sp_crear_usuario_con_perfil!", "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                cargarDatos();
            } else {
                String errorMsg = esEdicion ? "No se pudo actualizar el usuario." : "Error al ejecutar el procedimiento almacenado de creación.";
                if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
                    errorMsg += "\n\nMotivo:\n" + impl.getUltimoError();
                }
                JOptionPane.showMessageDialog(dialog, errorMsg, "Error de Persistencia", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void abrirDialogoNuevaMateria() {
        JDialog dialog = new JDialog(this, "Registrar Nueva Materia", true);
        dialog.setSize(440, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.setBorder(new EmptyBorder(16, 20, 10, 20));

        JTextField txtCodigo = EstiloUI.crearCampoTexto();
        JTextField txtNombre = EstiloUI.crearCampoTexto();
        JSpinner spCreditos = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        JSpinner spSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));

        JComboBox<String> cbProfesor = new JComboBox<>();
        cbProfesor.addItem("Sin asignar");
        for (Usuario u : listaCompleta) {
            if (u.getRol() == RolUsuario.PROFESOR) {
                cbProfesor.addItem(u.getIdUsuario() + " — " + u.getNombreCompleto());
            }
        }

        panel.add(new JLabel("Código Materia (*):")); panel.add(txtCodigo);
        panel.add(new JLabel("Nombre Materia (*):")); panel.add(txtNombre);
        panel.add(new JLabel("Créditos (*):")); panel.add(spCreditos);
        panel.add(new JLabel("Semestre (*):")); panel.add(spSemestre);
        panel.add(new JLabel("Profesor Asignado:")); panel.add(cbProfesor);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnGuardar = EstiloUI.crearBotonPrimario("Guardar Materia");
        JButton btnCancelar = EstiloUI.crearBotonSecundario("Cancelar");
        botones.add(btnCancelar);
        botones.add(btnGuardar);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(botones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dialog.dispose());
        btnGuardar.addActionListener(e -> {
            String cod = txtCodigo.getText().trim().toUpperCase();
            String nom = txtNombre.getText().trim();
            if (cod.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El 'Código Materia' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtCodigo.requestFocus();
                return;
            }
            if (nom.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "El 'Nombre Materia' es obligatorio.", "Campo Requerido", JOptionPane.WARNING_MESSAGE);
                txtNombre.requestFocus();
                return;
            }

            Materia m = new Materia(cod, nom, (Integer) spCreditos.getValue(), (Integer) spSemestre.getValue());
            String profSel = (String) cbProfesor.getSelectedItem();
            if (profSel != null && !"Sin asignar".equals(profSel)) {
                m.setProfesorId(profSel.split(" — ")[0].trim());
            }

            if (materiaDAO.guardar(m)) {
                JOptionPane.showMessageDialog(dialog, "Materia registrada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                cargarMaterias();
            } else {
                String err = materiaDAO.getUltimoError() != null ? materiaDAO.getUltimoError() : "Error desconocido al guardar la materia.";
                JOptionPane.showMessageDialog(dialog, "No se pudo guardar la materia:\n" + err, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void asignarProfesorAMateriaSeleccionada() {
        int fila = tablaMaterias.getSelectedRow();
        if (fila < 0 || fila >= listaMaterias.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una materia de la tabla antes de asignar un profesor.", "Selección Requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> opciones = new ArrayList<>();
        for (Usuario u : listaCompleta) {
            if (u.getRol() == RolUsuario.PROFESOR) {
                opciones.add(u.getIdUsuario() + " — " + u.getNombreCompleto());
            }
        }
        if (opciones.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay usuarios con rol PROFESOR registrados para asignar.", "Sin Docentes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Materia seleccionada = listaMaterias.get(fila);
        String elegido = (String) JOptionPane.showInputDialog(
                this,
                "Seleccione el profesor para '" + seleccionada.getNombreMateria() + "':",
                "Asignación Docente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones.toArray(),
                opciones.get(0)
        );

        if (elegido != null) {
            String idProf = elegido.split(" — ")[0].trim();
            if (materiaDAO.asignarProfesor(seleccionada.getCodigoMateria(), idProf)) {
                JOptionPane.showMessageDialog(this, "Profesor asignado correctamente a " + seleccionada.getCodigoMateria() + ".", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarMaterias();
            } else {
                String err = materiaDAO.getUltimoError() != null ? materiaDAO.getUltimoError() : "No se pudo asignar el profesor.";
                JOptionPane.showMessageDialog(this, err, "Error al Asignar Profesor", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void desplegarReportesGlobales() {
        ReporteGlobalDTO rep = usuarioDAO.obtenerReporteMetricasGlobales();
        String reporte = String.format("""
                REPORTE DE MÉTRICAS GLOBALES (sp_reporte_metricas_globales)
                ------------------------------------------------------------
                Total de Usuarios Registrados: %d
                
                Distribución por Estado:
                  • Activos:    %d
                  • Inactivos:  %d
                  • Bloqueados: %d
                
                Distribución por Rol Institucional:
                  • Administradores: %d
                  • Docentes / Profesores: %d
                  • Estudiantes Matriculados: %d
                ------------------------------------------------------------
                Origen: PostgreSQL (Neon Tech)
                """,
                rep.getTotalUsuarios(),
                rep.getTotalActivos(),
                rep.getTotalInactivos(),
                rep.getTotalBloqueados(),
                rep.getTotalAdministradores(),
                rep.getTotalProfesores(),
                rep.getTotalEstudiantes()
        );

        JOptionPane.showMessageDialog(this, reporte, "Métricas Consolidadas del Sistema", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarPanelAdmin() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}

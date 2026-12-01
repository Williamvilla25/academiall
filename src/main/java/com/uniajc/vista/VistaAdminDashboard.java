package com.uniajc.vista;

import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.Administrador;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.ReporteGlobalDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.modelo.enums.EstadoUsuario;
import com.uniajc.modelo.enums.RolUsuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class VistaAdminDashboard extends JFrame {
    private final IUsuarioDAO usuarioDAO;
    private final Usuario usuarioActual;

    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtFiltro;

    // Tarjetas KPI
    private JLabel lblKpiTotal;
    private JLabel lblKpiActivos;
    private JLabel lblKpiAdmins;
    private JLabel lblKpiProfes;
    private JLabel lblKpiEstudiantes;

    private List<Usuario> listaCompleta = new ArrayList<>();

    // Paleta de colores moderna
    private static final Color COLOR_FONDO = new Color(248, 250, 252);
    private static final Color COLOR_PRIMARIO = new Color(37, 99, 235);
    private static final Color COLOR_PRIMARIO_DARK = new Color(29, 78, 216);
    private static final Color COLOR_BORDE = new Color(226, 232, 240);
    private static final Color COLOR_TEXTO = new Color(15, 23, 42);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);

    public VistaAdminDashboard(IUsuarioDAO usuarioDAO, Usuario usuarioActual) {
        this.usuarioDAO = usuarioDAO;
        this.usuarioActual = usuarioActual;
        inicializarUI();
        cargarDatos();
    }

    private void inicializarUI() {
        String adminNombre = usuarioActual != null ? usuarioActual.getNombreCompleto() : "Administrador";
        setTitle("Academiall — Panel de Control Administrativo (" + adminNombre + ")");
        setSize(960, 640);
        setMinimumSize(new Dimension(840, 520));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_FONDO);

        JPanel panelContenedor = new JPanel(new BorderLayout(14, 14));
        panelContenedor.setBackground(COLOR_FONDO);
        panelContenedor.setBorder(new EmptyBorder(16, 18, 16, 18));

        // 1. Cabecera y Tarjetas KPI
        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(COLOR_FONDO);
        panelNorte.add(crearCabecera(adminNombre), BorderLayout.NORTH);
        panelNorte.add(crearPanelKpi(), BorderLayout.SOUTH);
        panelContenedor.add(panelNorte, BorderLayout.NORTH);

        // 2. Centro: Barra de búsqueda y Tabla estilizada
        JPanel panelCentro = new JPanel(new BorderLayout(8, 8));
        panelCentro.setBackground(Color.WHITE);
        panelCentro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        panelCentro.add(crearBarraBusqueda(), BorderLayout.NORTH);
        panelCentro.add(crearTablaUsuarios(), BorderLayout.CENTER);
        panelContenedor.add(panelCentro, BorderLayout.CENTER);

        // 3. Panel de Acciones Inferior
        panelContenedor.add(crearPanelAcciones(), BorderLayout.SOUTH);

        add(panelContenedor);
    }

    private Component crearCabecera(String adminNombre) {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel("Gestión Centralizada de Usuarios y Auditoría");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(COLOR_TEXTO);

        JLabel lblSub = new JLabel("Sesión activa: " + adminNombre + " | Perfil: ADMINISTRADOR");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(COLOR_MUTED);

        JPanel infoAdmin = new JPanel(new GridLayout(2, 1, 2, 2));
        infoAdmin.setBackground(COLOR_FONDO);
        infoAdmin.add(lblTitulo);
        infoAdmin.add(lblSub);

        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnCerrarSesion.setBackground(Color.WHITE);
        btnCerrarSesion.setForeground(new Color(220, 38, 38));
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btnCerrarSesion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrarSesion.addActionListener(e -> {
            new VistaLogin().mostrarVentana();
            dispose();
        });

        cabecera.add(infoAdmin, BorderLayout.WEST);
        cabecera.add(btnCerrarSesion, BorderLayout.EAST);
        return cabecera;
    }

    private Component crearPanelKpi() {
        JPanel panelKpi = new JPanel(new GridLayout(1, 5, 10, 10));
        panelKpi.setBackground(COLOR_FONDO);

        lblKpiTotal = new JLabel("0", SwingConstants.CENTER);
        lblKpiActivos = new JLabel("0", SwingConstants.CENTER);
        lblKpiAdmins = new JLabel("0", SwingConstants.CENTER);
        lblKpiProfes = new JLabel("0", SwingConstants.CENTER);
        lblKpiEstudiantes = new JLabel("0", SwingConstants.CENTER);

        panelKpi.add(crearTarjetaKpi("TOTAL USUARIOS", lblKpiTotal, new Color(30, 41, 59)));
        panelKpi.add(crearTarjetaKpi("ACTIVOS EN BD", lblKpiActivos, new Color(16, 185, 129)));
        panelKpi.add(crearTarjetaKpi("ADMINISTRADORES", lblKpiAdmins, new Color(99, 102, 241)));
        panelKpi.add(crearTarjetaKpi("PROFESORES", lblKpiProfes, new Color(245, 158, 11)));
        panelKpi.add(crearTarjetaKpi("ESTUDIANTES", lblKpiEstudiantes, new Color(14, 165, 233)));

        return panelKpi;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor, Color colorAcento) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTit.setForeground(COLOR_MUTED);

        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValor.setForeground(colorAcento);

        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private Component crearBarraBusqueda() {
        JPanel barra = new JPanel(new BorderLayout(8, 8));
        barra.setBackground(Color.WHITE);

        JLabel lblBuscar = new JLabel("🔍 Buscar usuario:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBuscar.setForeground(COLOR_TEXTO);

        txtFiltro = new JTextField();
        txtFiltro.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtFiltro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));

        txtFiltro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarTabla(txtFiltro.getText().trim());
            }
        });

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnLimpiar.setBackground(COLOR_FONDO);
        btnLimpiar.setFocusPainted(false);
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
        tablaUsuarios.setRowHeight(28);
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaUsuarios.getTableHeader().setBackground(new Color(241, 245, 249));
        tablaUsuarios.getTableHeader().setForeground(COLOR_TEXTO);
        tablaUsuarios.setGridColor(new Color(241, 245, 249));

        // Renderizador con Badge de colores para Rol y Estado
        tablaUsuarios.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    if (column == 5) { // Columna Estado
                        String est = String.valueOf(value);
                        if ("ACTIVO".equalsIgnoreCase(est)) {
                            c.setForeground(new Color(16, 185, 129));
                            setFont(getFont().deriveFont(Font.BOLD));
                        } else if ("BLOQUEADO".equalsIgnoreCase(est)) {
                            c.setForeground(new Color(220, 38, 38));
                            setFont(getFont().deriveFont(Font.BOLD));
                        } else {
                            c.setForeground(COLOR_MUTED);
                        }
                    } else if (column == 4) { // Columna Rol
                        c.setForeground(COLOR_PRIMARIO_DARK);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(COLOR_TEXTO);
                    }
                }
                return c;
            }
        });

        return new JScrollPane(tablaUsuarios);
    }

    private Component crearPanelAcciones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setBackground(COLOR_FONDO);

        JButton btnRefrescar = new JButton("Actualizar Datos");
        btnRefrescar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRefrescar.setBackground(Color.WHITE);
        btnRefrescar.setFocusPainted(false);
        btnRefrescar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefrescar.addActionListener(e -> cargarDatos());

        JButton btnCambiarEstado = new JButton("Cambiar Estado (SP)");
        btnCambiarEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCambiarEstado.setBackground(new Color(241, 245, 249));
        btnCambiarEstado.setForeground(COLOR_TEXTO);
        btnCambiarEstado.setFocusPainted(false);
        btnCambiarEstado.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCambiarEstado.addActionListener(e -> cambiarEstadoSeleccionado());

        JButton btnReporteSP = new JButton("Métricas Avanzadas (SP)");
        btnReporteSP.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReporteSP.setBackground(new Color(224, 231, 255));
        btnReporteSP.setForeground(COLOR_PRIMARIO_DARK);
        btnReporteSP.setFocusPainted(false);
        btnReporteSP.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReporteSP.addActionListener(e -> desplegarReportesGlobales());

        JButton btnNuevo = new JButton("+ Crear Usuario (SP)");
        btnNuevo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnNuevo.setBackground(COLOR_PRIMARIO);
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFocusPainted(false);
        btnNuevo.setBorderPainted(false);
        btnNuevo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNuevo.addActionListener(e -> abrirDialogoNuevoUsuario());

        panel.add(btnRefrescar);
        panel.add(btnCambiarEstado);
        panel.add(btnReporteSP);
        panel.add(btnNuevo);
        return panel;
    }

    public void cargarDatos() {
        listaCompleta = usuarioDAO.listarTodos();
        filtrarTabla(txtFiltro != null ? txtFiltro.getText().trim() : "");
        actualizarKpis();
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
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla.", "Atención", JOptionPane.WARNING_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Estado actualizado con éxito mediante sp_cambiar_estado_usuario.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarDatos();
            } else {
                String errorMsg = "No se pudo actualizar el estado del usuario.";
                if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
                    errorMsg += "\n\nCausa (SP): " + impl.getUltimoError();
                }
                JOptionPane.showMessageDialog(this, errorMsg, "Restricción de Seguridad", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void abrirDialogoNuevoUsuario() {
        JDialog dialog = new JDialog(this, "Crear Usuario con Procedimiento Almacenado", true);
        dialog.setSize(480, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panelCampos = new JPanel(new GridLayout(9, 2, 8, 8));
        panelCampos.setBorder(new EmptyBorder(16, 20, 10, 20));

        JTextField txtId = new JTextField();
        JTextField txtNombre = new JTextField();
        JTextField txtApellido = new JTextField();
        JTextField txtCorreo = new JTextField();
        JTextField txtTelefono = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JComboBox<RolUsuario> cbRol = new JComboBox<>(RolUsuario.values());

        JLabel lblDinamico1 = new JLabel("Nivel Acceso:");
        JTextField txtDinamico1 = new JTextField("NIVEL_1");
        JLabel lblDinamico2 = new JLabel("Departamento:");
        JTextField txtDinamico2 = new JTextField("Sistemas");

        panelCampos.add(new JLabel("ID Usuario (*):")); panelCampos.add(txtId);
        panelCampos.add(new JLabel("Nombre (*):")); panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Apellido (*):")); panelCampos.add(txtApellido);
        panelCampos.add(new JLabel("Correo Institucional (*):")); panelCampos.add(txtCorreo);
        panelCampos.add(new JLabel("Teléfono:")); panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Contraseña (*):")); panelCampos.add(txtPass);
        panelCampos.add(new JLabel("Rol Asignado (*):")); panelCampos.add(cbRol);
        panelCampos.add(lblDinamico1); panelCampos.add(txtDinamico1);
        panelCampos.add(lblDinamico2); panelCampos.add(txtDinamico2);

        cbRol.addActionListener(e -> {
            RolUsuario sel = (RolUsuario) cbRol.getSelectedItem();
            if (sel == RolUsuario.ADMINISTRADOR) {
                lblDinamico1.setText("Nivel Acceso:");
                txtDinamico1.setText("NIVEL_1");
                lblDinamico2.setText("Departamento:");
                txtDinamico2.setText("Sistemas");
            } else if (sel == RolUsuario.PROFESOR) {
                lblDinamico1.setText("Código Docente:");
                txtDinamico1.setText(txtId.getText().isEmpty() ? "PROF-01" : "PROF-" + txtId.getText().trim());
                lblDinamico2.setText("Especialidad:");
                txtDinamico2.setText("Ingeniería de Software");
            } else {
                lblDinamico1.setText("Código Estudiante:");
                txtDinamico1.setText(txtId.getText().isEmpty() ? "EST-01" : "EST-" + txtId.getText().trim());
                lblDinamico2.setText("Carrera / Programa:");
                txtDinamico2.setText("Ingeniería de Sistemas");
            }
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnGuardar = new JButton("Guardar con SP");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.setBackground(COLOR_PRIMARIO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Segoe UI", Font.BOLD, 12));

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

            if (id.isEmpty() || nom.isEmpty() || cor.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Por favor complete todos los campos obligatorios (*).", "Campos Requeridos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Usuario nuevo;
            String extra1 = txtDinamico1.getText().trim();
            String extra2 = txtDinamico2.getText().trim();

            switch (rol) {
                case ADMINISTRADOR:
                    nuevo = new Administrador(id, nom, ape, cor, tel, pass, EstadoUsuario.ACTIVO, extra1.isEmpty() ? "NIVEL_1" : extra1, extra2.isEmpty() ? "General" : extra2);
                    break;
                case PROFESOR:
                    nuevo = new Profesor(id, nom, ape, cor, tel, pass, EstadoUsuario.ACTIVO, extra2.isEmpty() ? "General" : extra2, extra1.isEmpty() ? "PROF-" + id : extra1);
                    break;
                case ESTUDIANTE:
                default:
                    nuevo = new Estudiante(id, nom, ape, cor, tel, pass, EstadoUsuario.ACTIVO, extra1.isEmpty() ? "EST-" + id : extra1, extra2.isEmpty() ? "Ingeniería" : extra2, 1);
                    break;
            }

            boolean insertado = usuarioDAO.insertar(nuevo);
            if (insertado) {
                JOptionPane.showMessageDialog(dialog, "¡Usuario registrado correctamente con sp_crear_usuario_con_perfil!", "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                cargarDatos();
            } else {
                String errorMsg = "Error al ejecutar el procedimiento almacenado de creación.";
                if (usuarioDAO instanceof UsuarioDAOImpl impl && impl.getUltimoError() != null) {
                    errorMsg += "\n\nCausa exacta:\n" + impl.getUltimoError();
                }
                JOptionPane.showMessageDialog(dialog, errorMsg, "Error de Inserción", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    public void desplegarReportesGlobales() {
        ReporteGlobalDTO rep = usuarioDAO.obtenerReporteMetricasGlobales();
        String reporte = String.format("""
                📊 REPORTE DE MÉTRICAS GLOBALES (sp_reporte_metricas_globales)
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

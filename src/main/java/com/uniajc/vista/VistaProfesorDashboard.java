package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorNotas;
import com.uniajc.dao.IMateriaDAO;
import com.uniajc.dao.MateriaDAOImpl;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.ResumenCursoDTO;
import com.uniajc.modelo.Usuario;
import com.uniajc.util.ErrorMensajeUtil;

public class VistaProfesorDashboard extends JFrame {
    private final Usuario usuarioActual;
    private final ControladorNotas controladorNotas;
    private final IMateriaDAO materiaDAO;

    private JComboBox<String> cbMaterias;
    private final List<Materia> materiasDisponibles = new ArrayList<>();

    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private JTextField txtNota1;
    private JTextField txtNota2;
    private JTextField txtObservaciones;
    private JLabel lblPreviewPromedio;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JButton btnResumen;

    public VistaProfesorDashboard() {
        this(null, new MateriaDAOImpl());
    }

    public VistaProfesorDashboard(Usuario usuarioActual) {
        this(usuarioActual, new MateriaDAOImpl());
    }

    public VistaProfesorDashboard(Usuario usuarioActual, IMateriaDAO materiaDAO) {
        this.usuarioActual = usuarioActual;
        this.controladorNotas = new ControladorNotas();
        this.materiaDAO = materiaDAO;

        String nombreDocente = usuarioActual != null ? usuarioActual.getNombreCompleto() : "Docente";
        setTitle("Academiall — Panel Docente (" + nombreDocente + ")");
        setSize(960, 640);
        setMinimumSize(new Dimension(840, 520));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(EstiloUI.COLOR_FONDO);

        initComponents(nombreDocente);
        cargarMaterias();
    }

    private void initComponents(String nombreDocente) {
        JPanel panelContenedor = new JPanel(new BorderLayout(14, 14));
        panelContenedor.setBackground(EstiloUI.COLOR_FONDO);
        panelContenedor.setBorder(new EmptyBorder(16, 18, 16, 18));

        // 1. Cabecera institucional consistente + filtro de materia
        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(EstiloUI.COLOR_FONDO);
        panelNorte.add(EstiloUI.crearCabecera(
                "Gestión de Calificaciones de Estudiantes",
                "Sesión activa: " + nombreDocente + " | Perfil: PROFESOR",
                this
        ), BorderLayout.NORTH);

        JPanel panelFiltro = EstiloUI.crearCard(new BorderLayout(10, 10), 12);
        JLabel lblCurso = new JLabel("Asignatura:");
        lblCurso.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCurso.setForeground(EstiloUI.COLOR_TEXTO);

        cbMaterias = new JComboBox<>();
        cbMaterias.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cbMaterias.setBackground(EstiloUI.COLOR_FONDO);
        cbMaterias.setForeground(EstiloUI.COLOR_TEXTO);
        cbMaterias.setRenderer(new ListCellRenderer<String>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends String> list, String value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel item = new JLabel(value != null ? value : "");
                item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                item.setOpaque(true);
                item.setBorder(new EmptyBorder(4, 8, 4, 8));
                if (isSelected) {
                    item.setBackground(EstiloUI.COLOR_PRIMARIO);
                    item.setForeground(EstiloUI.COLOR_FONDO);
                } else {
                    item.setBackground(EstiloUI.COLOR_CARD);
                    item.setForeground(EstiloUI.COLOR_TEXTO);
                }
                return item;
            }
        });
        cbMaterias.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton flecha = new JButton("▼");
                flecha.setFont(new Font("Segoe UI", Font.BOLD, 10));
                flecha.setBackground(EstiloUI.COLOR_PRIMARIO_DARK);
                flecha.setForeground(EstiloUI.COLOR_TEXTO);
                flecha.setFocusPainted(false);
                flecha.setBorder(new EmptyBorder(0, 8, 0, 8));
                return flecha;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(EstiloUI.COLOR_FONDO);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        cbMaterias.addActionListener(e -> cargarEstudiantesDelCurso());

        JPanel panelFiltroAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFiltroAcciones.setBackground(EstiloUI.COLOR_CARD);
        JButton btnRefrescar = EstiloUI.crearBotonSecundario("Actualizar Lista");
        btnRefrescar.addActionListener(e -> cargarEstudiantesDelCurso());
        btnResumen = EstiloUI.crearBotonSecundario("Estadísticas del Curso");
        btnResumen.addActionListener(e -> mostrarResumenCurso());
        panelFiltroAcciones.add(btnRefrescar);
        panelFiltroAcciones.add(btnResumen);

        panelFiltro.add(lblCurso, BorderLayout.WEST);
        panelFiltro.add(cbMaterias, BorderLayout.CENTER);
        panelFiltro.add(panelFiltroAcciones, BorderLayout.EAST);
        panelNorte.add(panelFiltro, BorderLayout.SOUTH);

        panelContenedor.add(panelNorte, BorderLayout.NORTH);

        // 2. Tabla de Estudiantes dentro de card
        JPanel panelTablaCard = EstiloUI.crearCard(new BorderLayout(8, 8), 14);
        String[] columnas = {"ID Matrícula", "Código Est.", "Estudiante", "Parcial 1", "Parcial 2", "Promedio", "Estado", "Observaciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaEstudiantes = new JTable(modeloTabla);
        EstiloUI.estilizarTabla(tablaEstudiantes, 6);

        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarFilaSeleccionada();
            }
        });

        JScrollPane scrollEst = new JScrollPane(tablaEstudiantes);
        scrollEst.getViewport().setBackground(EstiloUI.COLOR_CARD);
        panelTablaCard.add(scrollEst, BorderLayout.CENTER);
        panelContenedor.add(panelTablaCard, BorderLayout.CENTER);

        // 3. Formulario Inferior dentro de card
        JPanel panelFormularioCard = EstiloUI.crearCard(new BorderLayout(10, 10), 14);

        JPanel headerForm = new JPanel(new BorderLayout());
        headerForm.setBackground(EstiloUI.COLOR_CARD);

        JLabel lblSubtituloForm = new JLabel("Digitar Calificaciones (Rango permitido: 0.0 - 5.0)");
        lblSubtituloForm.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSubtituloForm.setForeground(EstiloUI.COLOR_TEXTO);

        lblPreviewPromedio = new JLabel("Promedio proyectado: —");
        lblPreviewPromedio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPreviewPromedio.setForeground(EstiloUI.COLOR_MUTED);

        headerForm.add(lblSubtituloForm, BorderLayout.WEST);
        headerForm.add(lblPreviewPromedio, BorderLayout.EAST);
        panelFormularioCard.add(headerForm, BorderLayout.NORTH);

        JPanel gridCampos = new JPanel(new GridLayout(2, 4, 12, 10));
        gridCampos.setBackground(EstiloUI.COLOR_CARD);

        txtNota1 = EstiloUI.crearCampoTexto();
        txtNota2 = EstiloUI.crearCampoTexto();
        txtObservaciones = EstiloUI.crearCampoTexto();

        JLabel lblN1 = new JLabel("Nota Parcial 1:");
        lblN1.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblN1.setForeground(EstiloUI.COLOR_TEXTO);

        JLabel lblN2 = new JLabel("Nota Parcial 2:");
        lblN2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblN2.setForeground(EstiloUI.COLOR_TEXTO);

        JLabel lblObs = new JLabel("Observaciones:");
        lblObs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblObs.setForeground(EstiloUI.COLOR_TEXTO);

        btnGuardar = EstiloUI.crearBotonPrimario("Guardar Nota");
        btnLimpiar = EstiloUI.crearBotonSecundario("Limpiar");

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelBotones.setBackground(EstiloUI.COLOR_CARD);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardar);

        gridCampos.add(lblN1);
        gridCampos.add(txtNota1);
        gridCampos.add(lblN2);
        gridCampos.add(txtNota2);
        gridCampos.add(lblObs);
        gridCampos.add(txtObservaciones);
        gridCampos.add(new JLabel());
        gridCampos.add(panelBotones);

        panelFormularioCard.add(gridCampos, BorderLayout.CENTER);
        panelContenedor.add(panelFormularioCard, BorderLayout.SOUTH);

        add(panelContenedor);

        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardar.addActionListener(e -> accionGuardarNota());

        KeyAdapter previewListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                actualizarPreviewPromedio();
            }
        };
        txtNota1.addKeyListener(previewListener);
        txtNota2.addKeyListener(previewListener);
    }

    private void actualizarPreviewPromedio() {
        String s1 = txtNota1.getText().trim().replace(",", ".");
        String s2 = txtNota2.getText().trim().replace(",", ".");
        if (s1.isEmpty() || s2.isEmpty()) {
            lblPreviewPromedio.setText("Promedio proyectado: —");
            lblPreviewPromedio.setForeground(EstiloUI.COLOR_MUTED);
            return;
        }
        try {
            BigDecimal n1 = new BigDecimal(s1);
            BigDecimal n2 = new BigDecimal(s2);
            BigDecimal prom = controladorNotas.calcularNotaFinalPreview(n1, n2);
            String estado = controladorNotas.proyectarEstado(prom);
            lblPreviewPromedio.setText("Promedio proyectado: " + prom + " (" + estado + ")");
            lblPreviewPromedio.setForeground("APROBADA".equals(estado) ? EstiloUI.COLOR_EXITO : EstiloUI.COLOR_PELIGRO);
        } catch (Exception ex) {
            lblPreviewPromedio.setText("Promedio proyectado: Valores fuera de rango (0.0 - 5.0)");
            lblPreviewPromedio.setForeground(EstiloUI.COLOR_PELIGRO);
        }
    }

    private String obtenerIdProfesorActual() {
        if (usuarioActual instanceof Profesor prof && prof.getCodigoProfesor() != null && !prof.getCodigoProfesor().isBlank()) {
            return usuarioActual.getIdUsuario() != null ? usuarioActual.getIdUsuario() : prof.getCodigoProfesor();
        }
        return usuarioActual != null ? usuarioActual.getIdUsuario() : null;
    }

    private void cargarMaterias() {
        materiasDisponibles.clear();
        cbMaterias.removeAllItems();

        String idProfesor = obtenerIdProfesorActual();
        List<Materia> lista = idProfesor != null ? materiaDAO.listarPorProfesor(idProfesor) : new ArrayList<>();
        if (lista.isEmpty()) {
            lista = materiaDAO.listarTodas();
        }

        materiasDisponibles.addAll(lista);
        for (Materia m : materiasDisponibles) {
            cbMaterias.addItem(m.getCodigoMateria() + " — " + m.getNombreMateria());
        }

        if (!materiasDisponibles.isEmpty()) {
            cbMaterias.setSelectedIndex(0);
            cargarEstudiantesDelCurso();
        }
    }

    private Materia obtenerMateriaSeleccionada() {
        int idx = cbMaterias.getSelectedIndex();
        if (idx < 0 || idx >= materiasDisponibles.size()) {
            return null;
        }
        return materiasDisponibles.get(idx);
    }

    private void cargarEstudiantesDelCurso() {
        modeloTabla.setRowCount(0);
        Materia materia = obtenerMateriaSeleccionada();
        if (materia == null) {
            return;
        }
        try {
            List<EstudianteCalificacionDTO> lista = controladorNotas.listarEstudiantesPorMateriaYProfesor(
                    materia.getCodigoMateria(),
                    obtenerIdProfesorActual()
            );
            for (EstudianteCalificacionDTO dto : lista) {
                modeloTabla.addRow(new Object[]{
                        dto.getIdMatricula(),
                        dto.getCodigoEstudiante(),
                        dto.getNombreEstudiante(),
                        dto.getNota1() != null ? dto.getNota1() : "—",
                        dto.getNota2() != null ? dto.getNota2() : "—",
                        dto.getNotaFinal() != null ? dto.getNotaFinal() : "—",
                        dto.getEstadoMatricula() != null ? dto.getEstadoMatricula() : "INSCRITA",
                        dto.getObservaciones() != null ? dto.getObservaciones() : ""
                });
            }
        } catch (SQLException e) {
            EstiloUI.mostrarAviso(this,
                    "Error al Cargar Estudiantes",
                    "No se pudieron cargar los estudiantes del curso '" + materia.getNombreMateria() + "':\n"
                            + ErrorMensajeUtil.traducirSQLException(e));
        }
    }

    private void mostrarResumenCurso() {
        Materia materia = obtenerMateriaSeleccionada();
        if (materia == null) {
            EstiloUI.mostrarAviso(this,
                    "Asignatura Requerida",
                    "Seleccione una asignatura para consultar sus estadísticas.");
            return;
        }
        try {
            ResumenCursoDTO res = controladorNotas.obtenerResumenCurso(materia.getCodigoMateria());
            String mensaje = String.format("""
                    Estadísticas de %s (%s)
                    ----------------------------------------
- Total de Estudiantes: %d
- Aprobados:            %d
- Reprobados:           %d
- Promedio General:     %s
                    """,
                    materia.getNombreMateria(),
                    materia.getCodigoMateria(),
                    res.getTotalAlumnos(),
                    res.getAprobados(),
                    res.getReprobados(),
                    res.getPromedioGeneral()
            );
            EstiloUI.mostrarAviso(this, "Resumen Académico del Curso", mensaje);
        } catch (SQLException e) {
            EstiloUI.mostrarAviso(this,
                    "Error de Consulta",
                    "No se pudieron consultar las estadísticas del curso:\n" + ErrorMensajeUtil.traducirSQLException(e));
        }
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila < 0) {
            return;
        }
        Object p1 = modeloTabla.getValueAt(fila, 3);
        Object p2 = modeloTabla.getValueAt(fila, 4);
        Object obs = modeloTabla.getValueAt(fila, 7);
        txtNota1.setText(p1 != null && !"—".equals(String.valueOf(p1)) ? String.valueOf(p1) : "");
        txtNota2.setText(p2 != null && !"—".equals(String.valueOf(p2)) ? String.valueOf(p2) : "");
        txtObservaciones.setText(obs != null ? String.valueOf(obs) : "");
        actualizarPreviewPromedio();
    }

    private void limpiarFormulario() {
        txtNota1.setText("");
        txtNota2.setText("");
        txtObservaciones.setText("");
        tablaEstudiantes.clearSelection();
        actualizarPreviewPromedio();
    }

    private void accionGuardarNota() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila < 0) {
            EstiloUI.mostrarAviso(this,
                    "Selección Requerida",
                    "Seleccione una fila de estudiante en la tabla antes de guardar una calificación.");
            return;
        }

        String idMatricula = String.valueOf(modeloTabla.getValueAt(fila, 0)).trim();
        if (idMatricula.isEmpty()) {
            EstiloUI.mostrarAviso(this,
                    "Matrícula Inválida",
                    "La fila seleccionada no tiene un ID de matrícula válido.");
            return;
        }

        String s1 = txtNota1.getText().trim().replace(",", ".");
        String s2 = txtNota2.getText().trim().replace(",", ".");
        if (s1.isEmpty() || s2.isEmpty()) {
            EstiloUI.mostrarAviso(this,
                    "Campos Obligatorios",
                    "Debe ingresar tanto la 'Nota Parcial 1' como la 'Nota Parcial 2'.");
            return;
        }

        BigDecimal n1;
        BigDecimal n2;
        try {
            n1 = new BigDecimal(s1);
        } catch (NumberFormatException ex) {
            EstiloUI.mostrarAviso(this,
                    "Formato Numérico Inválido",
                    "La 'Nota Parcial 1' ('" + s1 + "') no es un número decimal válido (ejemplo: 4.5).");
            txtNota1.requestFocus();
            return;
        }

        try {
            n2 = new BigDecimal(s2);
        } catch (NumberFormatException ex) {
            EstiloUI.mostrarAviso(this,
                    "Formato Numérico Inválido",
                    "La 'Nota Parcial 2' ('" + s2 + "') no es un número decimal válido (ejemplo: 3.8).");
            txtNota2.requestFocus();
            return;
        }

        try {
            controladorNotas.guardarCalificacion(idMatricula, n1, n2, txtObservaciones.getText().trim());
            BigDecimal promedio = controladorNotas.calcularPromedio(n1, n2);
            String estado = controladorNotas.proyectarEstado(promedio);
            EstiloUI.mostrarAviso(this,
                    "Operación Exitosa",
                    "Calificación guardada con éxito para la matrícula " + idMatricula + ".\n"
                            + "Promedio final: " + promedio + " (" + estado + ")");
            cargarEstudiantesDelCurso();
        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAviso(this,
                    "Nota Fuera de Rango",
                    ex.getMessage());
        } catch (SQLException ex) {
            EstiloUI.mostrarAviso(this,
                    "Error de Persistencia",
                    "No se pudo guardar la calificación en la base de datos:\n"
                            + ErrorMensajeUtil.traducirSQLException(ex));
        }
    }

    public void mostrarVentana() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    public JTable getTablaEstudiantes() { return tablaEstudiantes; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JTextField getTxtNota1() { return txtNota1; }
    public JTextField getTxtNota2() { return txtNota2; }
    public JTextField getTxtObservaciones() { return txtObservaciones; }
    public JButton getBtnGuardar() { return btnGuardar; }
}
package com.uniajc.vista;

import com.uniajc.controlador.ControladorNotas;
import com.uniajc.dao.MateriaDAOImpl;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Profesor;
import com.uniajc.modelo.ResumenCursoDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VistaProfesorDashboard extends JFrame {

    private final ControladorNotas controladorNotas;
    private final Profesor profesor;
    private List<Materia> materiasAsignadas;

    private JComboBox<MateriaOption> comboAsignaturas;
    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;

    private JTextField txtIdMatricula;
    private JTextField txtNota1;
    private JTextField txtNota2;
    private JTextField txtObservaciones;
    private JLabel lblCalculoVivo;
    private JButton btnGuardar;
    private JButton btnEstadisticas;

    public VistaProfesorDashboard() {
        this(null, null);
    }

    public VistaProfesorDashboard(Profesor profesor, List<Materia> materiasAsignadas) {
        this.profesor = profesor;
        this.materiasAsignadas = materiasAsignadas;
        this.controladorNotas = new ControladorNotas();

        setTitle("Academiall - Panel Docente");
        setSize(980, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        cargarAsignaturas();
        cargarTablaEstudiantes();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Encabezado + Selector de Asignaturas + Botón Estadísticas
        JPanel panelSuperior = new JPanel(new BorderLayout(8, 8));
        panelSuperior.setBorder(new EmptyBorder(10, 12, 0, 12));

        String nombreDocente = (profesor != null && profesor.getNombre() != null)
                ? profesor.getNombre()
                : "Docente";
        JLabel lblTitulo = new JLabel("Gestión de Calificaciones — " + nombreDocente, SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panelFiltros.add(new JLabel("Asignatura:"));

        comboAsignaturas = new JComboBox<>();
        comboAsignaturas.setPreferredSize(new Dimension(280, 28));
        comboAsignaturas.addActionListener(e -> cargarTablaEstudiantes());
        panelFiltros.add(comboAsignaturas);

        btnEstadisticas = new JButton("Estadísticas del Curso");
        btnEstadisticas.addActionListener(e -> mostrarModalEstadisticas());
        panelFiltros.add(btnEstadisticas);

        panelSuperior.add(panelFiltros, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        // Tabla estilizada de calificaciones
        String[] columnas = {
                "Matrícula", "Código", "Nombre Alumno",
                "Parcial 1", "Parcial 2", "Nota Final", "Estado", "Observaciones"
        };
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setRowHeight(28);
        tablaEstudiantes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEstudiantes.getColumnModel().getColumn(6).setCellRenderer(new EstadoBadgeRenderer());

        // Precarga al clic en una fila
        tablaEstudiantes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                precargarFilaSeleccionada();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaEstudiantes);
        scrollPane.setBorder(new EmptyBorder(0, 12, 0, 12));
        add(scrollPane, BorderLayout.CENTER);

        // Formulario inferior + Cálculo en vivo
        JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
        panelInferior.setBorder(new EmptyBorder(0, 12, 12, 12));

        JPanel panelFormulario = new JPanel(new GridLayout(2, 5, 8, 6));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Digitar o Actualizar Calificaciones"));

        txtIdMatricula = new JTextField();
        txtIdMatricula.setEditable(false);
        txtNota1 = new JTextField();
        txtNota2 = new JTextField();
        txtObservaciones = new JTextField();
        btnGuardar = new JButton("Guardar Nota");
        btnGuardar.addActionListener(e -> guardarCalificacion());

        DocumentListener listenerCalculoVivo = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarCalculoEnVivo();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarCalculoEnVivo();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarCalculoEnVivo();
            }
        };
        txtNota1.getDocument().addDocumentListener(listenerCalculoVivo);
        txtNota2.getDocument().addDocumentListener(listenerCalculoVivo);

        panelFormulario.add(new JLabel("Matrícula:"));
        panelFormulario.add(new JLabel("Parcial 1 (0.0 - 5.0):"));
        panelFormulario.add(new JLabel("Parcial 2 (0.0 - 5.0):"));
        panelFormulario.add(new JLabel("Observaciones:"));
        panelFormulario.add(new JLabel("Acción:"));

        panelFormulario.add(txtIdMatricula);
        panelFormulario.add(txtNota1);
        panelFormulario.add(txtNota2);
        panelFormulario.add(txtObservaciones);
        panelFormulario.add(btnGuardar);

        panelInferior.add(panelFormulario, BorderLayout.CENTER);

        lblCalculoVivo = new JLabel("Cálculo en vivo: Promedio -- | Estado proyectado: --");
        lblCalculoVivo.setFont(new Font("Arial", Font.BOLD, 13));
        panelInferior.add(lblCalculoVivo, BorderLayout.SOUTH);

        add(panelInferior, BorderLayout.SOUTH);
    }

    private void cargarAsignaturas() {
        comboAsignaturas.removeAllItems();
        List<Materia> lista = new ArrayList<>();

        if (materiasAsignadas != null && !materiasAsignadas.isEmpty()) {
            lista.addAll(materiasAsignadas);
        } else {
            try {
                MateriaDAOImpl materiaDAO = new MateriaDAOImpl();
                lista.addAll(materiaDAO.listarTodas());
            } catch (Exception ignored) {
                // Si se abre la vista sin BD o aún no existe listarTodas(), queda vacía sin
                // romper
            }
        }

        for (Materia m : lista) {
            comboAsignaturas.addItem(new MateriaOption(m));
        }
    }

    private MateriaOption getAsignaturaSeleccionada() {
        return (MateriaOption) comboAsignaturas.getSelectedItem();
    }

    private void cargarTablaEstudiantes() {
        modeloTabla.setRowCount(0);
        MateriaOption seleccionada = getAsignaturaSeleccionada();
        if (seleccionada == null) {
            return;
        }

        String idProfesor = (profesor != null) ? profesor.getIdUsuario() : null;
        try {
            List<EstudianteCalificacionDTO> estudiantes = controladorNotas
                    .listarEstudiantesPorMateriaYProfesor(seleccionada.getCodigo(), idProfesor);

            for (EstudianteCalificacionDTO est : estudiantes) {
                String estado = (est.getEstadoMatricula() != null && !est.getEstadoMatricula().isBlank())
                        ? est.getEstadoMatricula().toUpperCase()
                        : "INSCRITA";

                modeloTabla.addRow(new Object[] {
                        est.getIdMatricula(),
                        est.getCodigoEstudiante(),
                        est.getNombreEstudiante(),
                        est.getNota1() != null ? est.getNota1() : "-",
                        est.getNota2() != null ? est.getNota2() : "-",
                        est.getNotaFinal() != null ? est.getNotaFinal() : "-",
                        estado,
                        est.getObservaciones() != null ? est.getObservaciones() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudieron cargar los estudiantes: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void precargarFilaSeleccionada() {
        int fila = tablaEstudiantes.getSelectedRow();
        if (fila < 0) {
            return;
        }

        txtIdMatricula.setText(valorCelda(fila, 0));
        String p1 = valorCelda(fila, 3);
        String p2 = valorCelda(fila, 4);
        txtNota1.setText("-".equals(p1) ? "" : p1);
        txtNota2.setText("-".equals(p2) ? "" : p2);
        txtObservaciones.setText(valorCelda(fila, 7));
        actualizarCalculoEnVivo();
    }

    private void actualizarCalculoEnVivo() {
        try {
            BigDecimal n1 = parsearNota(txtNota1.getText());
            BigDecimal n2 = parsearNota(txtNota2.getText());
            BigDecimal promedio = controladorNotas.calcularNotaFinalPreview(n1, n2);
            String estado = controladorNotas.proyectarEstado(promedio);
            lblCalculoVivo.setText(
                    String.format("Cálculo en vivo: Promedio %.2f | Estado proyectado: %s", promedio, estado));
        } catch (Exception ex) {
            lblCalculoVivo.setText("Cálculo en vivo: -- | Estado proyectado: --");
        }
    }

    private void guardarCalificacion() {
        try {
            String idMatricula = txtIdMatricula.getText().trim();
            BigDecimal n1 = parsearNota(txtNota1.getText());
            BigDecimal n2 = parsearNota(txtNota2.getText());
            String obs = txtObservaciones.getText().trim();

            controladorNotas.guardarCalificacion(idMatricula, n1, n2, obs.isEmpty() ? null : obs);
            JOptionPane.showMessageDialog(this, "Calificación guardada correctamente.");
            cargarTablaEstudiantes();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación / Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void mostrarModalEstadisticas() {
        MateriaOption seleccionada = getAsignaturaSeleccionada();
        if (seleccionada == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una asignatura primero.");
            return;
        }

        try {
            ResumenCursoDTO resumen = controladorNotas.obtenerResumenCurso(seleccionada.getCodigo());
            String mensaje = String.format(
                    "Asignatura: %s%n%n" +
                            "Total Alumnos: %d%n" +
                            "Aprobados: %d (%.1f%%)%n" +
                            "Reprobados: %d (%.1f%%)%n" +
                            "Promedio General del Curso: %.2f",
                    seleccionada,
                    resumen.getTotalAlumnos(),
                    resumen.getAprobados(), resumen.getPorcentajeAprobados(),
                    resumen.getReprobados(), resumen.getPorcentajeReprobados(),
                    resumen.getPromedioGeneral());
            JOptionPane.showMessageDialog(this, mensaje, "Estadísticas del Curso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al consultar estadísticas: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private BigDecimal parsearNota(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Nota vacía");
        }
        return new BigDecimal(texto.trim().replace(',', '.'));
    }

    private String valorCelda(int fila, int columna) {
        Object val = modeloTabla.getValueAt(fila, columna);
        return val != null ? val.toString() : "";
    }

    private static class MateriaOption {
        private final Materia materia;

        MateriaOption(Materia materia) {
            this.materia = materia;
        }

        String getCodigo() {
            try {
                // Soporta tanto getCodigoMateria() como getIdMateria() según tu clase Materia
                return (String) Materia.class.getMethod("getCodigoMateria").invoke(materia);
            } catch (Exception e) {
                try {
                    return (String) Materia.class.getMethod("getIdMateria").invoke(materia);
                } catch (Exception ignored) {
                    return materia.toString();
                }
            }
        }

        @Override
        public String toString() {
            try {
                Object nombre = Materia.class.getMethod("getNombre").invoke(materia);
                return nombre != null ? nombre.toString() : getCodigo();
            } catch (Exception e) {
                return materia.toString();
            }
        }
    }

    private static class EstadoBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setOpaque(true);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));

            String estado = value != null ? value.toString().trim().toUpperCase() : "INSCRITA";
            if (!isSelected) {
                switch (estado) {
                    case "APROBADA":
                        lbl.setBackground(new Color(212, 237, 218));
                        lbl.setForeground(new Color(21, 87, 36));
                        break;
                    case "REPROBADA":
                        lbl.setBackground(new Color(248, 215, 218));
                        lbl.setForeground(new Color(114, 28, 36));
                        break;
                    default:
                        lbl.setBackground(new Color(209, 236, 241));
                        lbl.setForeground(new Color(12, 84, 96));
                        break;
                }
            }
            return lbl;
        }
    }

    public JTable getTablaEstudiantes() {
        return tablaEstudiantes;
    }

    public DefaultTableModel getModeloTabla() {
        return modeloTabla;
    }

    public JTextField getTxtNota1() {
        return txtNota1;
    }

    public JTextField getTxtNota2() {
        return txtNota2;
    }

    public JTextField getTxtObservaciones() {
        return txtObservaciones;
    }

    public JButton getBtnGuardar() {
        return btnGuardar;
    }
}
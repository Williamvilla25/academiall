package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorAcademico;
import com.uniajc.dao.MateriaDAOImpl;
import com.uniajc.dao.MatriculaDAOImpl;
import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;
import com.uniajc.modelo.Usuario;

public class VistaAcademica extends JFrame {

    private final ControladorAcademico controlador;
    private final Usuario usuarioActual;
    private final String codigoEstudiantil;

    private JTable tablaOferta;
    private DefaultTableModel modeloOferta;

    private JTable tablaInscritas;
    private DefaultTableModel modeloInscritas;

    private JButton btnMatricular;
    private JButton btnCancelarMatricula;

    private JPanel panelNotificacion;
    private JLabel lblNotificacion;
    private Timer timerNotificacion;

    private List<Materia> ofertaActual = new ArrayList<>();
    private List<Matricula> inscritasActuales = new ArrayList<>();

    public VistaAcademica() {
        this(null);
    }

    public VistaAcademica(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.controlador = new ControladorAcademico(new MateriaDAOImpl(), new MatriculaDAOImpl());
        this.codigoEstudiantil = resolverCodigoEstudiantil(usuarioActual);

        String nombreTitulo = obtenerNombreVisible(usuarioActual, "Invitado");

        setTitle("Módulo Académico - UNIAJC (" + nombreTitulo + ")");
        setSize(900, 580);
        setMinimumSize(new Dimension(760, 480));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel contenedor = new JPanel(new BorderLayout(10, 10));
        contenedor.setBorder(new EmptyBorder(12, 14, 12, 14));

        contenedor.add(crearPanelSuperior(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.addTab("Oferta Académica Disponible", crearPanelOferta());
        pestanas.addTab("Mis Asignaturas Inscritas", crearPanelInscritas());
        contenedor.add(pestanas, BorderLayout.CENTER);

        contenedor.add(crearPanelNotificacion(), BorderLayout.SOUTH);

        add(contenedor, BorderLayout.CENTER);
    }

    private Component crearPanelSuperior() {
        String nombre = obtenerNombreVisible(usuarioActual, "Invitado");
        String rol = (usuarioActual != null && usuarioActual.getRol() != null)
                ? usuarioActual.getRol().name()
                : "ESTUDIANTE";
        String carrera = resolverPropiedadTexto(usuarioActual,
                new String[]{"getCarrera", "getPrograma", "getProgramaAcademico"},
                "Ingeniería de Software");
        String semestre = resolverPropiedadTexto(usuarioActual,
                new String[]{"getSemestre", "getSemestreActual"},
                "N/A");

        JPanel card = new JPanel(new GridLayout(2, 2, 12, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Resumen del Estudiante — " + rol),
                new EmptyBorder(6, 10, 8, 10)
        ));

        Font fontBase = new Font("Segoe UI", Font.PLAIN, 13);

        JLabel lblNombre = new JLabel("Nombre: " + nombre);
        lblNombre.setFont(fontBase.deriveFont(Font.BOLD));

        JLabel lblCodigo = new JLabel("Código Estudiantil: " + codigoEstudiantil);
        lblCodigo.setFont(fontBase);

        JLabel lblCarrera = new JLabel("Carrera: " + carrera);
        lblCarrera.setFont(fontBase);

        JLabel lblSemestre = new JLabel("Semestre actual: " + semestre);
        lblSemestre.setFont(fontBase);

        card.add(lblNombre);
        card.add(lblCodigo);
        card.add(lblCarrera);
        card.add(lblSemestre);

        return card;
    }

    private Component crearPanelOferta() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));

        String[] columnas = {"Código", "Asignatura", "Créditos", "Semestre"};
        modeloOferta = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOferta = new JTable(modeloOferta);
        tablaOferta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaOferta.setRowHeight(26);
        tablaOferta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaOferta.getTableHeader().setReorderingAllowed(false);

        panel.add(new JScrollPane(tablaOferta), BorderLayout.CENTER);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRefrescar = new JButton("Actualizar Oferta");
        btnRefrescar.addActionListener(e -> cargarDatos());

        btnMatricular = new JButton("Matricular Asignatura");
        btnMatricular.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnMatricular.addActionListener(e -> accionMatricularAsignatura());

        barraAcciones.add(btnRefrescar);
        barraAcciones.add(btnMatricular);
        panel.add(barraAcciones, BorderLayout.SOUTH);

        return panel;
    }

    private Component crearPanelInscritas() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(10, 6, 6, 6));

        String[] columnas = {"Código Matrícula", "Código Materia", "Asignatura", "Créditos", "Semestre", "Estado"};
        modeloInscritas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaInscritas = new JTable(modeloInscritas);
        tablaInscritas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInscritas.setRowHeight(26);
        tablaInscritas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaInscritas.getTableHeader().setReorderingAllowed(false);
        tablaInscritas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarEstadoBotonCancelar();
            }
        });

        panel.add(new JScrollPane(tablaInscritas), BorderLayout.CENTER);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRefrescar = new JButton("Actualizar Lista");
        btnRefrescar.addActionListener(e -> cargarDatos());

        btnCancelarMatricula = new JButton("Cancelar Matrícula");
        btnCancelarMatricula.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancelarMatricula.setEnabled(false);
        btnCancelarMatricula.addActionListener(e -> accionCancelarMatricula());

        barraAcciones.add(btnRefrescar);
        barraAcciones.add(btnCancelarMatricula);
        panel.add(barraAcciones, BorderLayout.SOUTH);

        return panel;
    }

    private void actualizarEstadoBotonCancelar() {
        int fila = tablaInscritas.getSelectedRow();
        if (fila < 0 || fila >= inscritasActuales.size()) {
            btnCancelarMatricula.setEnabled(false);
            return;
        }
        Matricula seleccionada = inscritasActuales.get(fila);
        btnCancelarMatricula.setEnabled(seleccionada.getEstado() != EstadoMatricula.CANCELADA);
    }

    private Component crearPanelNotificacion() {
        panelNotificacion = new JPanel(new BorderLayout());
        panelNotificacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        panelNotificacion.setBackground(new Color(240, 244, 248));
        panelNotificacion.setVisible(false);

        lblNotificacion = new JLabel("", SwingConstants.LEFT);
        lblNotificacion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panelNotificacion.add(lblNotificacion, BorderLayout.CENTER);

        return panelNotificacion;
    }

    private void mostrarToast(String mensaje, boolean exito) {
        if (timerNotificacion != null && timerNotificacion.isRunning()) {
            timerNotificacion.stop();
        }

        if (exito) {
            panelNotificacion.setBackground(new Color(212, 237, 218));
            panelNotificacion.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(40, 167, 69)),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            lblNotificacion.setForeground(new Color(21, 87, 36));
        } else {
            panelNotificacion.setBackground(new Color(248, 215, 218));
            panelNotificacion.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 53, 69)),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            lblNotificacion.setForeground(new Color(114, 28, 36));
        }

        lblNotificacion.setText(mensaje);
        panelNotificacion.setVisible(true);
        panelNotificacion.revalidate();
        panelNotificacion.repaint();

        timerNotificacion = new Timer(4500, e -> panelNotificacion.setVisible(false));
        timerNotificacion.setRepeats(false);
        timerNotificacion.start();
    }

    private void cargarDatos() {
        try {
            ofertaActual = controlador.obtenerTodasLasMaterias();
            if (ofertaActual == null) {
                ofertaActual = new ArrayList<>();
            }

            modeloOferta.setRowCount(0);
            for (Materia m : ofertaActual) {
                modeloOferta.addRow(new Object[]{
                    m.getCodigoMateria(),
                    m.getNombreMateria(),
                    m.getCreditos(),
                    m.getSemestre()
                });
            }

            inscritasActuales = controlador.obtenerMateriasEstudiante(codigoEstudiantil);
            if (inscritasActuales == null) {
                inscritasActuales = new ArrayList<>();
            }

            modeloInscritas.setRowCount(0);
            for (Matricula mat : inscritasActuales) {
                Materia m = mat.getMateria();
                modeloInscritas.addRow(new Object[]{
                    mat.getIdMatricula(),
                    m != null ? m.getCodigoMateria() : "",
                    m != null ? m.getNombreMateria() : "",
                    m != null ? m.getCreditos() : 0,
                    m != null ? m.getSemestre() : 0,
                    mat.getEstado() != null ? mat.getEstado().name() : ""
                });
            }

            actualizarEstadoBotonCancelar();
        } catch (Exception e) {
            mostrarToast("Error al cargar los datos académicos: " + e.getMessage(), false);
        }
    }

    private void accionMatricularAsignatura() {
        int fila = tablaOferta.getSelectedRow();
        if (fila < 0 || fila >= ofertaActual.size()) {
            mostrarToast("Selecciona una asignatura de la Oferta Académica para matricular.", false);
            return;
        }

        Materia materiaSeleccionada = ofertaActual.get(fila);
        String nuevoId = "MAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        boolean ok = controlador.matricularMateria(nuevoId, codigoEstudiantil, materiaSeleccionada);
        if (ok) {
            cargarDatos();
            mostrarToast("Asignatura '" + materiaSeleccionada.getNombreMateria()
                    + "' matriculada con éxito (" + nuevoId + ").", true);
        } else {
            mostrarToast("No se pudo matricular '" + materiaSeleccionada.getNombreMateria()
                    + "'. Verifica si ya está inscrita o si cumple requisitos/cupo.", false);
        }
    }

    private void accionCancelarMatricula() {
        int fila = tablaInscritas.getSelectedRow();
        if (fila < 0 || fila >= inscritasActuales.size()) {
            mostrarToast("Selecciona una matrícula en 'Mis Asignaturas Inscritas' para cancelar.", false);
            return;
        }

        Matricula seleccionada = inscritasActuales.get(fila);
        if (seleccionada.getEstado() == EstadoMatricula.CANCELADA) {
            mostrarToast("La matrícula " + seleccionada.getIdMatricula() + " ya está CANCELADA.", false);
            return;
        }

        String nombreMateria = seleccionada.getMateria() != null
                ? seleccionada.getMateria().getNombreMateria()
                : seleccionada.getIdMatricula();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cancelar la matrícula " + seleccionada.getIdMatricula()
                        + " correspondiente a '" + nombreMateria + "'?",
                "Confirmar Cancelación de Matrícula",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        boolean ok = controlador.cancelarMatricula(seleccionada.getIdMatricula());
        if (ok) {
            cargarDatos();
            mostrarToast("Matrícula " + seleccionada.getIdMatricula() + " cancelada con éxito.", true);
        } else {
            mostrarToast("No se pudo cancelar la matrícula " + seleccionada.getIdMatricula()
                    + " (revisa que no tenga notas registradas).", false);
        }
    }

    private String obtenerNombreVisible(Usuario usuario, String defecto) {
        if (usuario == null) {
            return defecto;
        }
        String completo = usuario.getNombreCompleto();
        if (completo != null && !completo.trim().isBlank()) {
            return completo.trim();
        }
        if (usuario.getNombre() != null && !usuario.getNombre().isBlank()) {
            return usuario.getNombre().trim();
        }
        return defecto;
    }

    private String resolverCodigoEstudiantil(Usuario usuario) {
        String valor = resolverPropiedadTexto(usuario,
                new String[]{"getCodigoEstudiantil", "getCodigo"},
                null);
        if (valor != null && !valor.isBlank()) {
            return valor.trim();
        }
        if (usuario != null && usuario.getIdUsuario() != null && !usuario.getIdUsuario().isBlank()) {
            return usuario.getIdUsuario().trim();
        }
        return "EST-001";
    }

    private String resolverPropiedadTexto(Object target, String[] getters, String valorDefecto) {
        if (target == null) {
            return valorDefecto;
        }
        for (String nombreMetodo : getters) {
            try {
                Method m = target.getClass().getMethod(nombreMetodo);
                Object res = m.invoke(target);
                if (res != null && !String.valueOf(res).isBlank()) {
                    return String.valueOf(res).trim();
                }
            } catch (Exception ignored) {
            }
        }
        return valorDefecto;
    }

    public void mostrarVentana() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
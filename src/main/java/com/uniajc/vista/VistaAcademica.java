package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorAcademico;
import com.uniajc.dao.CalificacionDAOImpl;
import com.uniajc.dao.ICalificacionDAO;
import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.MateriaDAOImpl;
import com.uniajc.dao.MatriculaDAOImpl;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.EstadoMatricula;
import com.uniajc.modelo.EstudianteCalificacionDTO;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Matricula;
import com.uniajc.modelo.Usuario;
import com.uniajc.util.ErrorMensajeUtil;

public class VistaAcademica extends JFrame {

    private final ControladorAcademico controlador;
    private final ICalificacionDAO calificacionDAO;
    private final IUsuarioDAO usuarioDAO;
    private final Usuario usuarioActual;
    private final String codigoEstudiantil;

    private JTable tablaOferta;
    private DefaultTableModel modeloOferta;

    private JTable tablaInscritas;
    private DefaultTableModel modeloInscritas;

    private JTable tablaNotas;
    private DefaultTableModel modeloNotas;
    private JLabel lblPromedioGeneral;

    private JButton btnMatricular;
    private JButton btnCancelarMatricula;

    private JPanel panelNotificacion;
    private JLabel lblNotificacion;
    private Timer timerNotificacion;

    private List<Materia> ofertaActual = new ArrayList<>();
    private List<Matricula> inscritasActuales = new ArrayList<>();
    private Map<String, String> nombresDocentes = new HashMap<>();
    private Map<String, String> docentesPorCodigoMateria = new HashMap<>();

    public VistaAcademica() {
        this(null);
    }

    public VistaAcademica(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        this.controlador = new ControladorAcademico(new MateriaDAOImpl(), new MatriculaDAOImpl());
        this.calificacionDAO = new CalificacionDAOImpl();
        this.usuarioDAO = new UsuarioDAOImpl();
        this.codigoEstudiantil = resolverCodigoEstudiantil(usuarioActual);

        String nombreTitulo = obtenerNombreVisible(usuarioActual, "Invitado");

        setTitle("Academiall — Módulo Académico (" + nombreTitulo + ")");
        setSize(980, 660);
        setMinimumSize(new Dimension(840, 520));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(EstiloUI.COLOR_FONDO);

        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel contenedor = new JPanel(new BorderLayout(14, 14));
        contenedor.setBackground(EstiloUI.COLOR_FONDO);
        contenedor.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel panelNorte = new JPanel(new BorderLayout(10, 10));
        panelNorte.setBackground(EstiloUI.COLOR_FONDO);

        String nombre = obtenerNombreVisible(usuarioActual, "Invitado");
        String rol = (usuarioActual != null && usuarioActual.getRol() != null)
                ? usuarioActual.getRol().name()
                : "ESTUDIANTE";
        panelNorte.add(EstiloUI.crearCabecera(
                "Portal Académico y Gestión de Matrículas",
                "Sesión activa: " + nombre + " | Perfil: " + rol,
                this
        ), BorderLayout.NORTH);
        panelNorte.add(crearPanelSuperior(nombre, rol), BorderLayout.SOUTH);

        contenedor.add(panelNorte, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.setBackground(EstiloUI.COLOR_FONDO);
        pestanas.setForeground(EstiloUI.COLOR_TEXTO);
        pestanas.setOpaque(true);
        pestanas.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                highlight = EstiloUI.COLOR_PRIMARIO;
                lightHighlight = EstiloUI.COLOR_PRIMARIO;
                shadow = EstiloUI.COLOR_FONDO;
                darkShadow = EstiloUI.COLOR_FONDO;
                focus = EstiloUI.COLOR_PRIMARIO;
            }

            @Override
            protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                                            int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? EstiloUI.COLOR_PRIMARIO : EstiloUI.COLOR_PRIMARIO_DARK);
                g.fillRect(x, y, w, h);
            }

            @Override
            protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                                        int x, int y, int w, int h, boolean isSelected) {
                g.setColor(isSelected ? EstiloUI.COLOR_TEXTO : EstiloUI.COLOR_BORDE);
                g.drawRect(x, y, w - 1, h - 1);
            }

            @Override
            protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
                int width = tabPane.getWidth();
                int height = tabPane.getHeight();
                int tabAreaHeight = calculateTabAreaHeight(tabPlacement, runCount, maxTabHeight);
                g.setColor(EstiloUI.COLOR_BORDE);
                g.drawRect(0, tabAreaHeight, width - 1, height - tabAreaHeight - 1);
            }
        });
        pestanas.addTab("Oferta Académica Disponible", crearPanelOferta());
        pestanas.addTab("Mis Asignaturas Inscritas", crearPanelInscritas());
        pestanas.addTab("Mis Calificaciones", crearPanelCalificaciones());
        pestanas.addChangeListener(e -> actualizarColoresPestanas(pestanas));
        actualizarColoresPestanas(pestanas);
        contenedor.add(pestanas, BorderLayout.CENTER);

        contenedor.add(crearPanelNotificacion(), BorderLayout.SOUTH);

        add(contenedor, BorderLayout.CENTER);
    }

    private void actualizarColoresPestanas(JTabbedPane pestanas) {
        int seleccionada = pestanas.getSelectedIndex();
        for (int i = 0; i < pestanas.getTabCount(); i++) {
            if (i == seleccionada) {
                pestanas.setBackgroundAt(i, EstiloUI.COLOR_PRIMARIO);
                pestanas.setForegroundAt(i, EstiloUI.COLOR_TEXTO);
            } else {
                pestanas.setBackgroundAt(i, EstiloUI.COLOR_PRIMARIO_DARK);
                pestanas.setForegroundAt(i, EstiloUI.COLOR_MUTED);
            }
        }
        pestanas.repaint();
    }

    private Component crearPanelSuperior(String nombre, String rol) {
        String carrera = resolverPropiedadTexto(usuarioActual,
                new String[]{"getCarrera", "getPrograma", "getProgramaAcademico"},
                "Ingeniería de Software");
        String semestre = resolverPropiedadTexto(usuarioActual,
                new String[]{"getSemestre", "getSemestreActual"},
                "N/A");

        JPanel card = EstiloUI.crearCard(new GridLayout(2, 2, 14, 8), 14);
        Font fontBase = new Font("Segoe UI", Font.PLAIN, 13);

        JLabel lblNombre = new JLabel("Estudiante: " + nombre + " (" + rol + ")");
        lblNombre.setFont(fontBase.deriveFont(Font.BOLD));
        lblNombre.setForeground(EstiloUI.COLOR_TEXTO);

        JLabel lblCodigo = new JLabel("Código Estudiantil: " + codigoEstudiantil);
        lblCodigo.setFont(fontBase);
        lblCodigo.setForeground(EstiloUI.COLOR_TEXTO);

        JLabel lblCarrera = new JLabel("Programa Académico: " + carrera);
        lblCarrera.setFont(fontBase);
        lblCarrera.setForeground(EstiloUI.COLOR_MUTED);

        JLabel lblSemestre = new JLabel("Semestre Actual: " + semestre);
        lblSemestre.setFont(fontBase);
        lblSemestre.setForeground(EstiloUI.COLOR_MUTED);

        card.add(lblNombre);
        card.add(lblCodigo);
        card.add(lblCarrera);
        card.add(lblSemestre);

        return card;
    }

    private Component crearPanelOferta() {
        JPanel panel = EstiloUI.crearCard(new BorderLayout(10, 10), 12);

        String[] columnas = {"Código", "Asignatura", "Docente", "Créditos", "Semestre", "Cupos Disponibles"};
        modeloOferta = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOferta = new JTable(modeloOferta);
        EstiloUI.estilizarTabla(tablaOferta, -1);

        JScrollPane scrollOferta = new JScrollPane(tablaOferta);
        scrollOferta.getViewport().setBackground(EstiloUI.COLOR_CARD);
        panel.add(scrollOferta, BorderLayout.CENTER);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraAcciones.setBackground(EstiloUI.COLOR_CARD);

        JButton btnRefrescar = EstiloUI.crearBotonSecundario("Actualizar Oferta");
        btnRefrescar.addActionListener(e -> cargarDatos());

        btnMatricular = EstiloUI.crearBotonPrimario("Matricular Asignatura");
        btnMatricular.addActionListener(e -> accionMatricularAsignatura());

        barraAcciones.add(btnRefrescar);
        barraAcciones.add(btnMatricular);
        panel.add(barraAcciones, BorderLayout.SOUTH);

        return panel;
    }

    private Component crearPanelInscritas() {
        JPanel panel = EstiloUI.crearCard(new BorderLayout(10, 10), 12);

        String[] columnas = {"Código Matrícula", "Código Materia", "Asignatura", "Docente", "Créditos", "Semestre", "Estado"};
        modeloInscritas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaInscritas = new JTable(modeloInscritas);
        EstiloUI.estilizarTabla(tablaInscritas, 6);
        tablaInscritas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarEstadoBotonCancelar();
            }
        });

        JScrollPane scrollInscritas = new JScrollPane(tablaInscritas);
        scrollInscritas.getViewport().setBackground(EstiloUI.COLOR_CARD);
        panel.add(scrollInscritas, BorderLayout.CENTER);

        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barraAcciones.setBackground(EstiloUI.COLOR_CARD);

        JButton btnRefrescar = EstiloUI.crearBotonSecundario("Actualizar Lista");
        btnRefrescar.addActionListener(e -> cargarDatos());

        btnCancelarMatricula = EstiloUI.crearBotonPeligro("Cancelar Matrícula");
        btnCancelarMatricula.setEnabled(false);
        btnCancelarMatricula.addActionListener(e -> accionCancelarMatricula());

        barraAcciones.add(btnRefrescar);
        barraAcciones.add(btnCancelarMatricula);
        panel.add(barraAcciones, BorderLayout.SOUTH);

        return panel;
    }

    private Component crearPanelCalificaciones() {
        JPanel panel = EstiloUI.crearCard(new BorderLayout(10, 10), 12);

        String[] columnas = {"ID Matrícula", "Código", "Asignatura", "Docente", "Parcial 1", "Parcial 2", "Nota Final", "Estado", "Observaciones"};
        modeloNotas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaNotas = new JTable(modeloNotas);
        EstiloUI.estilizarTabla(tablaNotas, 7);

        JScrollPane scrollNotas = new JScrollPane(tablaNotas);
        scrollNotas.getViewport().setBackground(EstiloUI.COLOR_CARD);
        panel.add(scrollNotas, BorderLayout.CENTER);

        JPanel barraInferior = new JPanel(new BorderLayout());
        barraInferior.setBackground(EstiloUI.COLOR_CARD);

        lblPromedioGeneral = new JLabel("Promedio general acumulado: —");
        lblPromedioGeneral.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPromedioGeneral.setForeground(EstiloUI.COLOR_TEXTO);

        JButton btnRefrescarNotas = EstiloUI.crearBotonSecundario("Actualizar Notas");
        btnRefrescarNotas.addActionListener(e -> cargarDatos());

        barraInferior.add(lblPromedioGeneral, BorderLayout.WEST);
        barraInferior.add(btnRefrescarNotas, BorderLayout.EAST);
        panel.add(barraInferior, BorderLayout.SOUTH);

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
                BorderFactory.createLineBorder(EstiloUI.COLOR_BORDE, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        panelNotificacion.setBackground(EstiloUI.COLOR_CARD);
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
            panelNotificacion.setBackground(EstiloUI.COLOR_PRIMARIO_DARK);
            panelNotificacion.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(EstiloUI.COLOR_EXITO, 1, true),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            lblNotificacion.setForeground(EstiloUI.COLOR_EXITO);
        } else {
            panelNotificacion.setBackground(EstiloUI.COLOR_CARD);
            panelNotificacion.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(EstiloUI.COLOR_PELIGRO, 1, true),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            lblNotificacion.setForeground(EstiloUI.COLOR_PELIGRO);
        }

        lblNotificacion.setText(mensaje);
        panelNotificacion.setVisible(true);
        panelNotificacion.revalidate();
        panelNotificacion.repaint();

        timerNotificacion = new Timer(5000, e -> panelNotificacion.setVisible(false));
        timerNotificacion.setRepeats(false);
        timerNotificacion.start();
    }

    private void cargarNombresDocentes() {
        nombresDocentes.clear();
        List<Usuario> usuarios = usuarioDAO.listarTodos();
        if (usuarios != null) {
            for (Usuario u : usuarios) {
                if (u.getIdUsuario() != null && !u.getIdUsuario().isBlank()) {
                    String nombre = obtenerNombreVisible(u, u.getIdUsuario());
                    nombresDocentes.put(u.getIdUsuario().trim(), nombre);
                }
            }
        }
    }

    private void cargarDatos() {
        try {
            cargarNombresDocentes();

            ofertaActual = controlador.obtenerTodasLasMaterias();
            if (ofertaActual == null) {
                ofertaActual = new ArrayList<>();
            }

            docentesPorCodigoMateria.clear();
            modeloOferta.setRowCount(0);
            for (Materia m : ofertaActual) {
                String docente = resolverDocente(m);
                if (m.getCodigoMateria() != null && !m.getCodigoMateria().isBlank()) {
                    docentesPorCodigoMateria.put(m.getCodigoMateria().trim(), docente);
                }
                modeloOferta.addRow(new Object[]{
                    m.getCodigoMateria(),
                    m.getNombreMateria(),
                    docente,
                    m.getCreditos(),
                    m.getSemestre(),
                    m.getCuposDisponibles() + " / " + m.getCupoMaximo()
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
                    resolverDocenteInscrita(m),
                    m != null ? m.getCreditos() : 0,
                    m != null ? m.getSemestre() : 0,
                    mat.getEstado() != null ? mat.getEstado().name() : ""
                });
            }

            cargarBoletaCalificaciones();
            actualizarEstadoBotonCancelar();
        } catch (Exception e) {
            mostrarToast("No se pudieron cargar los datos académicos: " + e.getMessage(), false);
        }
    }

    private String resolverDocente(Materia m) {
        if (m == null) {
            return "Sin asignar";
        }
        String nombreDocente = resolverPropiedadTexto(m,
                new String[]{"getNombreProfesor", "getProfesorNombre", "getDocente"},
                null);
        if (nombreDocente != null && !nombreDocente.isBlank()) {
            return nombreDocente;
        }
        if (m.getProfesorId() != null && !m.getProfesorId().isBlank()) {
            String idProf = m.getProfesorId().trim();
            return nombresDocentes.getOrDefault(idProf, idProf);
        }
        return "Sin asignar";
    }

    private String resolverDocenteInscrita(Materia m) {
        String directo = resolverDocente(m);
        if (!"Sin asignar".equals(directo)) {
            return directo;
        }
        if (m != null && m.getCodigoMateria() != null && !m.getCodigoMateria().isBlank()) {
            return docentesPorCodigoMateria.getOrDefault(m.getCodigoMateria().trim(), "Sin asignar");
        }
        return "Sin asignar";
    }

    private String resolverDocentePorCodigoMateria(String codigoMateria) {
        if (codigoMateria != null && !codigoMateria.isBlank()) {
            return docentesPorCodigoMateria.getOrDefault(codigoMateria.trim(), "Sin asignar");
        }
        return "Sin asignar";
    }

    private void cargarBoletaCalificaciones() {
        modeloNotas.setRowCount(0);
        try {
            List<EstudianteCalificacionDTO> notas = calificacionDAO.listarCalificacionesPorEstudiante(codigoEstudiantil);
            BigDecimal suma = BigDecimal.ZERO;
            int conNota = 0;

            for (EstudianteCalificacionDTO dto : notas) {
                if (dto.getNotaFinal() != null) {
                    suma = suma.add(dto.getNotaFinal());
                    conNota++;
                }
                modeloNotas.addRow(new Object[]{
                        dto.getIdMatricula(),
                        dto.getCodigoEstudiante(),
                        dto.getNombreEstudiante(),
                        resolverDocentePorCodigoMateria(dto.getCodigoEstudiante()),
                        dto.getNota1() != null ? dto.getNota1() : "—",
                        dto.getNota2() != null ? dto.getNota2() : "—",
                        dto.getNotaFinal() != null ? dto.getNotaFinal() : "—",
                        dto.getEstadoMatricula() != null ? dto.getEstadoMatricula() : "INSCRITA",
                        dto.getObservaciones() != null ? dto.getObservaciones() : ""
                });
            }

            if (conNota > 0) {
                BigDecimal prom = suma.divide(BigDecimal.valueOf(conNota), 2, RoundingMode.HALF_UP);
                lblPromedioGeneral.setText("Promedio general acumulado (" + conNota + " asignaturas calificadas): " + prom);
            } else {
                lblPromedioGeneral.setText("Promedio general acumulado: Sin calificaciones registradas aún");
            }
        } catch (java.sql.SQLException e) {
            lblPromedioGeneral.setText("No se pudo consultar el historial de notas: " + ErrorMensajeUtil.traducirSQLException(e));
        }
    }

    private void accionMatricularAsignatura() {
        int fila = tablaOferta.getSelectedRow();
        if (fila < 0 || fila >= ofertaActual.size()) {
            mostrarToast("Seleccione una asignatura de la tabla 'Oferta Académica Disponible' antes de matricular.", false);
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
            String detalle = controlador.getUltimoError();
            if (detalle == null || detalle.isBlank()) {
                detalle = "No se pudo completar la matrícula en '" + materiaSeleccionada.getNombreMateria() + "'.";
            }
            mostrarToast(detalle, false);
        }
    }

    private void accionCancelarMatricula() {
        int fila = tablaInscritas.getSelectedRow();
        if (fila < 0 || fila >= inscritasActuales.size()) {
            mostrarToast("Seleccione una matrícula en la pestaña 'Mis Asignaturas Inscritas' para cancelar.", false);
            return;
        }

        Matricula seleccionada = inscritasActuales.get(fila);
        if (seleccionada.getEstado() == EstadoMatricula.CANCELADA) {
            mostrarToast("La matrícula " + seleccionada.getIdMatricula() + " ya se encuentra CANCELADA.", false);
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
            String detalle = controlador.getUltimoError();
            if (detalle == null || detalle.isBlank()) {
                detalle = "No se pudo cancelar la matrícula " + seleccionada.getIdMatricula() + ".";
            }
            mostrarToast(detalle, false);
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
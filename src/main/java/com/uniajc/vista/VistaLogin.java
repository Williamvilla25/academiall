package com.uniajc.vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.uniajc.controlador.ControladorLogin;
import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.Usuario;

public class VistaLogin extends JFrame {
    private final ControladorLogin controladorLogin;
    private final IUsuarioDAO usuarioDAO;

    private JTextField txtCorreo;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private JLabel lblMensaje;

    // Paleta Dark + Bright (#3B146B, #7B208F, #C9349B, #F36A78, #F87572, #FF9B55, #FFB458)
    private static final Color COLOR_DEGRADADO_INICIO = Color.decode("#2B0A54");
    private static final Color COLOR_DEGRADADO_MEDIO = Color.decode("#C9349B");
    private static final Color COLOR_DEGRADADO_FIN = Color.decode("#FFB458");
    private static final Color COLOR_CARD = Color.decode("#3B146B");
    private static final Color COLOR_PRIMARIO = Color.decode("#C9349B");
    private static final Color COLOR_PRIMARIO_HOVER = Color.decode("#FF9B55");
    private static final Color COLOR_ACENTO = Color.decode("#FFB458");
    private static final Color COLOR_TEXTO_TITULO = Color.decode("#FFB458");
    private static final Color COLOR_TEXTO_MUTED = Color.decode("#FF9B55");
    private static final Color COLOR_BORDE = Color.decode("#C9349B");
    private static final Color COLOR_CAMPO_FONDO = Color.decode("#2B0A54");
    private static final Color COLOR_CAMPO_TEXTO = Color.decode("#FFB458");
    private static final Color COLOR_TEXTO_BOTON = Color.decode("#2B0A54");
    private static final Color COLOR_ERROR = Color.decode("#FFB458");
    private static final Color COLOR_EXITO = Color.decode("#FFB458");

    public VistaLogin() {
        this(new UsuarioDAOImpl());
    }

    public VistaLogin(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
        this.controladorLogin = new ControladorLogin(usuarioDAO);
        inicializarUI();
    }

    private void inicializarUI() {
        setTitle("Academiall — Sistema de Gestión Universitaria");
        setSize(470, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panelEnvolvente = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                int w = getWidth();
                int h = getHeight();

                // Degradado diagonal oscuro -> magenta -> amarillo/naranja brillante
                GradientPaint gp1 = new GradientPaint(0, 0, COLOR_DEGRADADO_INICIO, w * 0.65f, h * 0.65f, COLOR_DEGRADADO_MEDIO);
                g2d.setPaint(gp1);
                g2d.fillRect(0, 0, w, h);

                GradientPaint gp2 = new GradientPaint(w * 0.35f, h * 0.35f, new Color(201, 52, 155, 0), w, h, COLOR_DEGRADADO_FIN);
                g2d.setPaint(gp2);
                g2d.fillRect(0, 0, w, h);

                g2d.dispose();
            }
        };
        panelEnvolvente.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Tarjeta principal centrada
        JPanel cardLogin = new JPanel();
        cardLogin.setLayout(new BoxLayout(cardLogin, BoxLayout.Y_AXIS));
        cardLogin.setBackground(COLOR_CARD);
        cardLogin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 2, true),
                new EmptyBorder(28, 36, 28, 36)
        ));
        cardLogin.setPreferredSize(new Dimension(390, 415));

        // Encabezado: solo ACADEMIALL arriba
        JLabel lblBadge = new JLabel("ACADEMIALL", SwingConstants.CENTER);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblBadge.setForeground(COLOR_ACENTO);
        lblBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        lblTitulo.setForeground(COLOR_TEXTO_TITULO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Ingresa tus credenciales institucionales", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitulo.setForeground(COLOR_TEXTO_MUTED);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardLogin.add(lblBadge);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 8)));
        cardLogin.add(lblTitulo);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 4)));
        cardLogin.add(lblSubtitulo);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 22)));

        // Bloque centrado con etiquetas y textos a la izquierda
        JPanel panelInputs = new JPanel();
        panelInputs.setLayout(new BoxLayout(panelInputs, BoxLayout.Y_AXIS));
        panelInputs.setBackground(COLOR_CARD);
        panelInputs.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelInputs.setMaximumSize(new Dimension(300, 160));

        JLabel lblCorreo = new JLabel("Correo Institucional", SwingConstants.LEFT);
        lblCorreo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCorreo.setForeground(COLOR_TEXTO_TITULO);
        lblCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtCorreo = crearCampoTexto();

        JLabel lblContrasena = new JLabel("Contraseña", SwingConstants.LEFT);
        lblContrasena.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblContrasena.setForeground(COLOR_TEXTO_TITULO);
        lblContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtContrasena = crearCampoContrasena();

        panelInputs.add(lblCorreo);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 5)));
        panelInputs.add(txtCorreo);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 14)));
        panelInputs.add(lblContrasena);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 5)));
        panelInputs.add(txtContrasena);

        // Label de Mensaje / Error centrado
        lblMensaje = new JLabel(" ", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMensaje.setForeground(COLOR_ERROR);
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblMensaje.setPreferredSize(new Dimension(300, 32));
        lblMensaje.setMaximumSize(new Dimension(300, 32));

        // Botón principal centrado
        btnIngresar = new JButton("Ingresar al Portal");
        btnIngresar.setPreferredSize(new Dimension(300, 42));
        btnIngresar.setMaximumSize(new Dimension(300, 42));
        btnIngresar.setMinimumSize(new Dimension(300, 42));
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIngresar.setBackground(COLOR_PRIMARIO);
        btnIngresar.setForeground(COLOR_TEXTO_BOTON);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACENTO, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnIngresar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (btnIngresar.isEnabled()) {
                    btnIngresar.setBackground(COLOR_PRIMARIO_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                if (btnIngresar.isEnabled()) {
                    btnIngresar.setBackground(COLOR_PRIMARIO);
                }
            }
        });

        cardLogin.add(panelInputs);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 10)));
        cardLogin.add(lblMensaje);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 8)));
        cardLogin.add(btnIngresar);

        panelEnvolvente.add(cardLogin);
        add(panelEnvolvente);

        // Eventos de interacción
        btnIngresar.addActionListener(e -> capturarCredenciales());
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    capturarCredenciales();
                }
            }
        };
        txtCorreo.addKeyListener(enterListener);
        txtContrasena.addKeyListener(enterListener);
    }

    private JTextField crearCampoTexto() {
        JTextField campo = new JTextField();
        configurarEstiloCampo(campo);
        return campo;
    }

    private JPasswordField crearCampoContrasena() {
        JPasswordField campo = new JPasswordField();
        configurarEstiloCampo(campo);
        return campo;
    }

    private void configurarEstiloCampo(JTextField campo) {
        Dimension size = new Dimension(300, 38);
        campo.setPreferredSize(size);
        campo.setMaximumSize(size);
        campo.setMinimumSize(size);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setBackground(COLOR_CAMPO_FONDO);
        campo.setForeground(COLOR_CAMPO_TEXTO);
        campo.setCaretColor(COLOR_ACENTO);
        campo.setHorizontalAlignment(JTextField.LEFT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(4, 12, 4, 12)
        ));

        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_ACENTO, 2, true),
                        new EmptyBorder(3, 11, 3, 11)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                        new EmptyBorder(4, 12, 4, 12)
                ));
            }
        });
    }

    public void capturarCredenciales() {
        String correo = txtCorreo.getText().trim();
        String pass = new String(txtContrasena.getPassword());

        if (correo.isEmpty()) {
            mostrarError("Por favor ingrese su correo institucional.");
            txtCorreo.requestFocus();
            return;
        }
        if (pass.isEmpty()) {
            mostrarError("Por favor ingrese su contraseña.");
            txtContrasena.requestFocus();
            return;
        }

        btnIngresar.setEnabled(false);
        btnIngresar.setText("Verificando...");

        SwingUtilities.invokeLater(() -> {
            try {
                boolean autenticado = controladorLogin.autenticar(correo, pass);
                if (autenticado) {
                    Usuario usuario = controladorLogin.obtenerUsuarioAutenticado(correo, pass);
                    mostrarExito("¡Bienvenido " + usuario.getNombre() + "!");
                    abrirDashboardSegunRol(usuario);
                } else {
                    String detalleError = controladorLogin.getUltimoError();
                    if (detalleError == null || detalleError.isBlank()) {
                        detalleError = "No fue posible validar tus credenciales.";
                    }
                    mostrarError("<html><div style='text-align:center;width:280px;'>" + detalleError + "</div></html>");
                }
            } finally {
                btnIngresar.setEnabled(true);
                btnIngresar.setText("Ingresar al Portal");
            }
        });
    }

    private void abrirDashboardSegunRol(Usuario usuario) {
        if (usuario.getRol() == null) {
            JOptionPane.showMessageDialog(this, "Tu cuenta no tiene un rol asignado. Contacta al administrador.", "Error de Perfil", JOptionPane.ERROR_MESSAGE);
            return;
        }

        switch (usuario.getRol()) {
            case ADMINISTRADOR:
                new VistaAdminDashboard(usuarioDAO, usuario).mostrarPanelAdmin();
                dispose();
                break;
            case ESTUDIANTE:
                new VistaAcademica(usuario).mostrarVentana();
                dispose();
                break;
            case PROFESOR:
                new VistaProfesorDashboard(usuario).mostrarVentana();
                dispose();
                break;
        }
    }

    public void mostrarError(String mensaje) {
        lblMensaje.setForeground(COLOR_ERROR);
        lblMensaje.setText(mensaje);
    }

    public void mostrarExito(String mensaje) {
        lblMensaje.setForeground(COLOR_EXITO);
        lblMensaje.setText(mensaje);
    }

    public void mostrarVentana() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    public static void main(String[] args) {
        new VistaLogin().mostrarVentana();
    }
}
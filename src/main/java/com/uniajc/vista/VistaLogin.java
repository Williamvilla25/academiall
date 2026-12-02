package com.uniajc.vista;

import com.uniajc.controlador.ControladorLogin;
import com.uniajc.dao.IUsuarioDAO;
import com.uniajc.dao.impl.UsuarioDAOImpl;
import com.uniajc.modelo.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class VistaLogin extends JFrame {
    private final ControladorLogin controladorLogin;
    private final IUsuarioDAO usuarioDAO;

    private JTextField txtCorreo;
    private JPasswordField txtContrasena;
    private JButton btnIngresar;
    private JLabel lblMensaje;

    // Paleta de colores moderna
    private static final Color COLOR_FONDO = new Color(243, 246, 250);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_PRIMARIO = new Color(37, 99, 235);
    private static final Color COLOR_PRIMARIO_HOVER = new Color(29, 78, 216);
    private static final Color COLOR_TEXTO_TITULO = new Color(15, 23, 42);
    private static final Color COLOR_TEXTO_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_BORDE = new Color(226, 232, 240);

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
        setSize(460, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(COLOR_FONDO);

        JPanel panelEnvolvente = new JPanel(new GridBagLayout());
        panelEnvolvente.setBackground(COLOR_FONDO);
        panelEnvolvente.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Tarjeta central con sombra simulada
        JPanel cardLogin = new JPanel();
        cardLogin.setLayout(new BoxLayout(cardLogin, BoxLayout.Y_AXIS));
        cardLogin.setBackground(COLOR_CARD);
        cardLogin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(30, 35, 30, 35)
        ));
        cardLogin.setPreferredSize(new Dimension(390, 390));

        // 1. Logotipo / Icono y Encabezado
        JLabel lblBadge = new JLabel("🎓 UNIAJC ACADEMIALL", SwingConstants.CENTER);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBadge.setForeground(COLOR_PRIMARIO);
        lblBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXTO_TITULO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Ingresa tus credenciales institucionales", SwingConstants.CENTER);
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitulo.setForeground(COLOR_TEXTO_MUTED);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardLogin.add(lblBadge);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 6)));
        cardLogin.add(lblTitulo);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 4)));
        cardLogin.add(lblSubtitulo);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 22)));

        // 2. Campo Correo
        JLabel lblCorreo = new JLabel("Correo Institucional");
        lblCorreo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCorreo.setForeground(COLOR_TEXTO_TITULO);
        lblCorreo.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtCorreo = new JTextField();
        txtCorreo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtCorreo.setPreferredSize(new Dimension(320, 36));
        txtCorreo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCorreo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        // 3. Campo Contraseña
        JLabel lblContrasena = new JLabel("Contraseña");
        lblContrasena.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblContrasena.setForeground(COLOR_TEXTO_TITULO);
        lblContrasena.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtContrasena = new JPasswordField();
        txtContrasena.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtContrasena.setPreferredSize(new Dimension(320, 36));
        txtContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtContrasena.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        // Label de Mensaje / Error
        lblMensaje = new JLabel(" ");
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMensaje.setForeground(new Color(220, 38, 38));
        lblMensaje.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 4. Botón Iniciar Sesión con estilo moderno
        btnIngresar = new JButton("Ingresar al Portal");
        btnIngresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnIngresar.setPreferredSize(new Dimension(320, 40));
        btnIngresar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnIngresar.setBackground(COLOR_PRIMARIO);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setBorderPainted(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Efecto hover en el botón
        btnIngresar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnIngresar.setBackground(COLOR_PRIMARIO_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnIngresar.setBackground(COLOR_PRIMARIO);
            }
        });

        // Contenedor para alinear campos
        JPanel panelInputs = new JPanel();
        panelInputs.setLayout(new BoxLayout(panelInputs, BoxLayout.Y_AXIS));
        panelInputs.setBackground(COLOR_CARD);

        lblCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtCorreo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelInputs.add(lblCorreo);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 4)));
        panelInputs.add(txtCorreo);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 12)));
        panelInputs.add(lblContrasena);
        panelInputs.add(Box.createRigidArea(new Dimension(0, 4)));
        panelInputs.add(txtContrasena);

        cardLogin.add(panelInputs);
        cardLogin.add(Box.createRigidArea(new Dimension(0, 8)));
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
                    mostrarError("<html><div style='text-align:center;width:300px;'>" + detalleError + "</div></html>");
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
        lblMensaje.setForeground(new Color(220, 38, 38));
        lblMensaje.setText(mensaje);
    }

    public void mostrarExito(String mensaje) {
        lblMensaje.setForeground(new Color(22, 163, 74));
        lblMensaje.setText(mensaje);
    }

    public void mostrarVentana() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    public static void main(String[] args) {
        new VistaLogin().mostrarVentana();
    }
}

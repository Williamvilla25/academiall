package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Window;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Paleta de colores, tipografía y componentes reutilizables para mantener
 * consistencia visual entre VistaLogin, VistaAdminDashboard, VistaAcademica
 * y VistaProfesorDashboard.
 */
public final class EstiloUI {

    // Paleta Dark + Bright / Vice City (#3B146B, #7B208F, #C9349B, #F36A78, #F87572, #FF9B55, #FFB458)
    public static final Color COLOR_FONDO = Color.decode("#2B0A54");
    public static final Color COLOR_FONDO_LOGIN = Color.decode("#2B0A54");
    public static final Color COLOR_CARD = Color.decode("#3B146B");
    public static final Color COLOR_PRIMARIO = Color.decode("#C9349B");
    public static final Color COLOR_PRIMARIO_DARK = Color.decode("#7B208F");
    public static final Color COLOR_PRIMARIO_SUAVE = Color.decode("#7B208F");
    public static final Color COLOR_BORDE = Color.decode("#C9349B");
    public static final Color COLOR_HEADER_TABLA = Color.decode("#7B208F");
    public static final Color COLOR_TEXTO = Color.decode("#FFB458");
    public static final Color COLOR_MUTED = Color.decode("#FF9B55");
    public static final Color COLOR_EXITO = Color.decode("#FFB458");
    public static final Color COLOR_PELIGRO = Color.decode("#F36A78");
    public static final Color COLOR_PELIGRO_BORDE = Color.decode("#F36A78");

    private EstiloUI() {}

    private static void estilizarBoton(JButton btn, Color fondoNormal, Color fondoPresionado, Color textoColor) {
        btn.setBackground(fondoNormal);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setUI(new BasicButtonUI() {
            @Override
            public void update(Graphics g, JComponent c) {
                AbstractButton b = (AbstractButton) c;
                Color bg = b.getModel().isPressed() || b.getModel().isArmed()
                        ? fondoPresionado
                        : fondoNormal;
                g.setColor(bg);
                g.fillRect(0, 0, c.getWidth(), c.getHeight());
                b.setForeground(textoColor);
                paint(g, c);
            }

            @Override
            protected void paintButtonPressed(Graphics g, AbstractButton b) {
                g.setColor(fondoPresionado);
                g.fillRect(0, 0, b.getWidth(), b.getHeight());
            }
        });
    }

    public static JPanel crearCabecera(String titulo, String subtitulo, JFrame ventanaActual) {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(COLOR_FONDO);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(COLOR_TEXTO);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(COLOR_MUTED);

        JPanel info = new JPanel(new GridLayout(2, 1, 2, 2));
        info.setBackground(COLOR_FONDO);
        info.add(lblTitulo);
        info.add(lblSub);

        JButton btnCerrarSesion = crearBotonCerrarSesion(ventanaActual);

        cabecera.add(info, BorderLayout.WEST);
        cabecera.add(btnCerrarSesion, BorderLayout.EAST);
        return cabecera;
    }

    public static JButton crearBotonCerrarSesion(JFrame ventanaActual) {
        JButton btn = new JButton("Cerrar Sesión");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_PELIGRO_BORDE, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        estilizarBoton(btn, COLOR_CARD, COLOR_PRIMARIO_DARK, COLOR_PELIGRO);
        btn.addActionListener(e -> {
            new VistaLogin().mostrarVentana();
            ventanaActual.dispose();
        });
        return btn;
    }

    public static JPanel crearCard(LayoutManager layout, int padding) {
        JPanel card = new JPanel(layout);
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(padding, padding, padding, padding)
        ));
        return card;
    }

    public static JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_TEXTO, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        estilizarBoton(btn, COLOR_PRIMARIO, COLOR_PRIMARIO_DARK, COLOR_FONDO);
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        estilizarBoton(btn, COLOR_PRIMARIO_DARK, COLOR_CARD, COLOR_TEXTO);
        return btn;
    }

    public static JButton crearBotonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_PELIGRO_BORDE, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        estilizarBoton(btn, COLOR_CARD, COLOR_PRIMARIO_DARK, COLOR_PELIGRO);
        return btn;
    }

    public static void estilizarTabla(JTable tabla, int columnaEstado) {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setBackground(COLOR_CARD);
        tabla.setForeground(COLOR_TEXTO);
        tabla.setSelectionBackground(COLOR_PRIMARIO);
        tabla.setSelectionForeground(COLOR_FONDO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tabla.getTableHeader().setForeground(COLOR_TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setGridColor(COLOR_PRIMARIO_DARK);

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? COLOR_CARD : COLOR_FONDO);
                    if (column == columnaEstado) {
                        String est = String.valueOf(value).trim().toUpperCase();
                        setFont(getFont().deriveFont(Font.BOLD));
                        if ("ACTIVO".equals(est) || "APROBADA".equals(est)) {
                            c.setForeground(COLOR_EXITO);
                        } else if ("BLOQUEADO".equals(est) || "REPROBADA".equals(est) || "CANCELADA".equals(est)) {
                            c.setForeground(COLOR_PELIGRO);
                        } else if ("INSCRITA".equals(est)) {
                            c.setForeground(COLOR_MUTED);
                        } else {
                            c.setForeground(COLOR_MUTED);
                        }
                    } else {
                        c.setForeground(COLOR_TEXTO);
                    }
                }
                return c;
            }
        });
    }

    public static JTextField crearCampoTexto() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txt.setBackground(COLOR_FONDO);
        txt.setForeground(COLOR_TEXTO);
        txt.setCaretColor(COLOR_TEXTO);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return txt;
    }

    public static void mostrarAviso(Component parent, String titulo, String mensaje) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panelPrincipal = new JPanel(new BorderLayout(14, 14));
        panelPrincipal.setBackground(COLOR_CARD);
        panelPrincipal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 2, true),
                new EmptyBorder(18, 22, 16, 22)
        ));

        String textoHtml = mensaje.replace("\n", "<br>");
        JLabel lblMensaje = new JLabel("<html><div style='width:320px;'>" + textoHtml + "</div></html>");
        lblMensaje.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMensaje.setForeground(COLOR_TEXTO);
        panelPrincipal.add(lblMensaje, BorderLayout.CENTER);

        JButton btnAceptar = crearBotonPrimario("Aceptar");
        btnAceptar.addActionListener(e -> dialog.dispose());

        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelBoton.setBackground(COLOR_CARD);
        panelBoton.add(btnAceptar);
        panelPrincipal.add(panelBoton, BorderLayout.SOUTH);

        dialog.setContentPane(panelPrincipal);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public static void mostrarExito(Component parent, String titulo, String mensaje) {
        mostrarAviso(parent, titulo, mensaje);
    }

    public static void mostrarAlerta(Component parent, String titulo, String mensaje) {
        mostrarAviso(parent, titulo, mensaje);
    }

    public static void mostrarError(Component parent, String titulo, String mensaje) {
        mostrarAviso(parent, titulo, mensaje);
    }
}
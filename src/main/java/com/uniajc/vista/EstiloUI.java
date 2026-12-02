package com.uniajc.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Paleta de colores, tipografía y componentes reutilizables para mantener
 * consistencia visual entre VistaLogin, VistaAdminDashboard, VistaAcademica
 * y VistaProfesorDashboard.
 */
public final class EstiloUI {

    public static final Color COLOR_FONDO = new Color(248, 250, 252);
    public static final Color COLOR_FONDO_LOGIN = new Color(243, 246, 250);
    public static final Color COLOR_CARD = Color.WHITE;
    public static final Color COLOR_PRIMARIO = new Color(37, 99, 235);
    public static final Color COLOR_PRIMARIO_DARK = new Color(29, 78, 216);
    public static final Color COLOR_PRIMARIO_SUAVE = new Color(224, 231, 255);
    public static final Color COLOR_BORDE = new Color(226, 232, 240);
    public static final Color COLOR_HEADER_TABLA = new Color(241, 245, 249);
    public static final Color COLOR_TEXTO = new Color(15, 23, 42);
    public static final Color COLOR_MUTED = new Color(100, 116, 139);
    public static final Color COLOR_EXITO = new Color(16, 185, 129);
    public static final Color COLOR_PELIGRO = new Color(220, 38, 38);
    public static final Color COLOR_PELIGRO_BORDE = new Color(254, 202, 202);

    private EstiloUI() {}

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
        btn.setBackground(Color.WHITE);
        btn.setForeground(COLOR_PELIGRO);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_PELIGRO_BORDE, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
        btn.setBackground(COLOR_PRIMARIO);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(COLOR_TEXTO);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static JButton crearBotonPeligro(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(COLOR_PELIGRO);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_PELIGRO_BORDE, 1, true),
                new EmptyBorder(7, 14, 7, 14)
        ));
        return btn;
    }

    public static void estilizarTabla(JTable tabla, int columnaEstado) {
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(COLOR_HEADER_TABLA);
        tabla.getTableHeader().setForeground(COLOR_TEXTO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setGridColor(COLOR_HEADER_TABLA);

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FONDO);
                    if (column == columnaEstado) {
                        String est = String.valueOf(value).trim().toUpperCase();
                        setFont(getFont().deriveFont(Font.BOLD));
                        if ("ACTIVO".equals(est) || "APROBADA".equals(est)) {
                            c.setForeground(COLOR_EXITO);
                        } else if ("BLOQUEADO".equals(est) || "REPROBADA".equals(est) || "CANCELADA".equals(est)) {
                            c.setForeground(COLOR_PELIGRO);
                        } else if ("INSCRITA".equals(est)) {
                            c.setForeground(COLOR_PRIMARIO_DARK);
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
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1, true),
                new EmptyBorder(5, 8, 5, 8)
        ));
        return txt;
    }
}

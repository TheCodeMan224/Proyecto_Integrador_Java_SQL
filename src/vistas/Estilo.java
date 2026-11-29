package vistas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class Estilo {
    static final Color TINTA = new Color(28, 42, 62);
    static final Color SECUNDARIO = new Color(101, 116, 139);
    static final Color FONDO = new Color(245, 247, 251);
    static final Color AZUL = new Color(40, 94, 210);
    static final Color BORDE = new Color(222, 228, 237);

    public static void preparar() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se conserva el estilo predeterminado si no se puede cargar el del sistema.
        }

        UIManager.put("Label.foreground", TINTA);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));
    }

    static JPanel pagina() {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBackground(FONDO);
        panel.setBorder(new EmptyBorder(28, 34, 28, 34));
        return panel;
    }

    static JPanel tarjeta() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(20, 22, 20, 22)));
        return panel;
    }

    static JLabel titulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 25));
        etiqueta.setForeground(TINTA);
        return etiqueta;
    }

    static JLabel subtitulo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        etiqueta.setForeground(SECUNDARIO);
        return etiqueta;
    }

    static JLabel etiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        etiqueta.setForeground(SECUNDARIO);
        return etiqueta;
    }

    static JTextField campo() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(220, 38));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(164, 172, 184)),
                new EmptyBorder(5, 10, 5, 10)));
        return campo;
    }

    static JPasswordField clave() {
        JPasswordField campo = new JPasswordField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(220, 38));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(164, 172, 184)),
                new EmptyBorder(5, 10, 5, 10)));
        return campo;
    }

    static JButton boton(String texto, boolean principal) {
        JButton boton = new JButton(texto);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(principal ? 150 : 112, 38));
        boton.setBackground(principal ? new Color(225, 236, 255) : Color.WHITE);
        boton.setForeground(Color.BLACK);

        if (principal) {
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(196, 216, 249)),
                    BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        } else {
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        }
        return boton;
    }

    static void tabla(JTable tabla) {
        tabla.setRowHeight(34);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setForeground(TINTA);
        tabla.setGridColor(new Color(238, 241, 246));
        tabla.setSelectionBackground(new Color(226, 237, 255));
        tabla.setSelectionForeground(TINTA);

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        encabezado.setBackground(new Color(246, 246, 246));
        encabezado.setForeground(Color.BLACK);
        encabezado.setReorderingAllowed(false);
        encabezado.setResizingAllowed(false);
        encabezado.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tabla, Object valor, boolean seleccionado, boolean enfocado,
                    int fila, int columna) {
                super.getTableCellRendererComponent(
                        tabla, valor, false, false, fila, columna);
                setForeground(Color.BLACK);
                setBackground(new Color(246, 246, 246));
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createMatteBorder(
                        0, 0, 1, 1, new Color(220, 220, 220)));
                return this;
            }
        });
        tabla.setFillsViewportHeight(true);
    }

    static JPanel encabezado(String titulo, String descripcion, JButton boton) {
        JPanel panel = new JPanel(new BorderLayout(12, 5));
        panel.setOpaque(false);

        int filas = descripcion == null || descripcion.isBlank() ? 1 : 2;
        JPanel textos = new JPanel(new GridLayout(filas, 1, 0, 4));
        textos.setOpaque(false);
        textos.add(titulo(titulo));

        if (filas == 2) {
            textos.add(subtitulo(descripcion));
        }

        panel.add(textos, BorderLayout.CENTER);

        if (boton != null) {
            panel.add(boton, BorderLayout.EAST);
        }
        return panel;
    }

    private Estilo() {
    }
}
package utp.Ac.Pa.sistema.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Colores, fuentes y metodos para crear componentes con la misma apariencia
 * en todas las pantallas de la aplicacion.
 */
public final class Estilo {

    public static final Color PRIMARIO = new Color(0x1F3A5F);
    public static final Color ACENTO = new Color(0x2E86C1);
    public static final Color EXITO = new Color(0x27AE60);
    public static final Color PELIGRO = new Color(0xC0392B);
    public static final Color NEUTRO = new Color(0x7F8C8D);
    public static final Color FONDO = new Color(0xF4F6F8);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(0x2C3E50);
    public static final Color BORDE = new Color(0xD5DBE1);
    public static final Color FILA_ALTERNA = new Color(0xEEF3F8);
    public static final Color SELECCION = new Color(0xCFE4F5);

    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 15);

    private Estilo() {
    }

    // ---------- Componentes ----------

    public static JButton boton(String texto, Color color) {
        JButton b = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = color;
                if (!isEnabled()) {
                    fondo = new Color(0xBDC3C7);
                } else if (getModel().isPressed()) {
                    fondo = color.darker();
                } else if (getModel().isRollover()) {
                    fondo = color.brighter();
                }
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FUENTE_NEGRITA);
        b.setForeground(BLANCO);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE);
        l.setForeground(TEXTO);
        return l;
    }

    public static JTextField campo(int columnas) {
        JTextField t = new JTextField(columnas);
        t.setFont(FUENTE);
        t.setForeground(TEXTO);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(4, 6, 4, 6)));
        return t;
    }

    /** Panel blanco con borde y titulo, para agrupar formularios y tablas. */
    public static JPanel tarjeta(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(BLANCO);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDE), " " + titulo + " ",
                        javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP,
                        FUENTE_TITULO, PRIMARIO),
                new EmptyBorder(8, 10, 10, 10)));
        return p;
    }

    /** Agrega una fila "etiqueta + campo" a un panel con GridBagLayout. */
    public static void fila(JPanel panel, int y, String texto, JComponent campo) {
        if (!(panel.getLayout() instanceof GridBagLayout)) {
            panel.setLayout(new GridBagLayout());
        }
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = y;
        g.insets = new Insets(5, 4, 5, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        panel.add(etiqueta(texto), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, g);
    }

    // ---------- Tablas ----------

    /** Modelo de tabla cuyas celdas no se pueden editar. */
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    public static JTable tabla(DefaultTableModel modelo) {
        // Si las columnas no caben, aparece barra horizontal en vez de cortar el texto;
        // si sobra espacio, las columnas se estiran para llenarlo.
        JTable t = new JTable(modelo) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() == null || getPreferredSize().width < getParent().getWidth();
            }
        };
        t.setFont(FUENTE);
        t.setForeground(TEXTO);
        t.setRowHeight(28);
        t.setGridColor(BORDE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(SELECCION);
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                           boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!seleccionada) {
                    setBackground(fila % 2 == 0 ? BLANCO : FILA_ALTERNA);
                }
                return this;
            }
        });

        JTableHeader cabecera = t.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                           boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(tabla, valor, false, false, fila, columna);
                setOpaque(true);
                setBackground(PRIMARIO);
                setForeground(BLANCO);
                setFont(FUENTE_NEGRITA);
                setHorizontalAlignment(LEFT);
                setBorder(new EmptyBorder(7, 8, 7, 8));
                return this;
            }
        });
        return t;
    }

    /** Define el ancho preferido de cada columna (se usan como proporciones al ajustar la tabla). */
    public static void anchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    public static JScrollPane desplazable(JComponent contenido) {
        JScrollPane s = new JScrollPane(contenido);
        if (contenido instanceof JTable) {
            s.setColumnHeaderView(((JTable) contenido).getTableHeader());
        }
        s.setBorder(BorderFactory.createLineBorder(BORDE));
        s.getViewport().setBackground(BLANCO);
        return s;
    }
}

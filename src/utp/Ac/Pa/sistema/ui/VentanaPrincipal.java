package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import utp.Ac.Pa.sistema.App;
import utp.Ac.Pa.sistema.domain.Administrador;

/** Ventana principal del sistema: encabezado, pestanas y registro de actividad. */
public class VentanaPrincipal extends JFrame {

    private final JTabbedPane pestanas = new JTabbedPane();
    private final List<PanelBase> paneles = new ArrayList<>();
    private final JTextArea areaLog = new JTextArea(4, 60);

    public static void mostrar(App app) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si falla, Swing usa su apariencia por defecto.
            }
            new VentanaPrincipal(app).setVisible(true);
        });
    }

    public VentanaPrincipal(App app) {
        super("Sistema de Gestion de Biblioteca Academica - UTP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Se adapta a la pantalla: abre maximizada (sirve con cualquier resolucion o escala de Windows).
        setMinimumSize(new Dimension(800, 520));
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        crearRegistroActividad();   // primero, para que los mensajes de las clases ya salgan en pantalla

        add(crearEncabezado(app), BorderLayout.NORTH);

        pestanas.setFont(Estilo.FUENTE_NEGRITA);
        agregarPestana("Libros", new PanelLibros(app));
        agregarPestana("Usuarios", new PanelUsuarios(app));
        agregarPestana("Pr\u00e9stamos y devoluciones", new PanelPrestamos(app));
        agregarPestana("Monto pendiente", new PanelMonto(app));
        agregarPestana("Reportes", new PanelReportes(app));
        pestanas.addChangeListener(e -> paneles.get(pestanas.getSelectedIndex()).refrescar());
        add(pestanas, BorderLayout.CENTER);

        add(crearPanelLog(), BorderLayout.SOUTH);
        System.out.println("Sistema iniciado. Bienvenido, " + app.getAdminPrincipal().getNombre() + ".");
    }

    private void agregarPestana(String titulo, PanelBase panel) {
        paneles.add(panel);
        pestanas.addTab(titulo, panel);
    }

    private JPanel crearEncabezado(App app) {
        Administrador admin = app.getAdminPrincipal();

        JLabel titulo = new JLabel("Sistema de Gesti\u00f3n de Biblioteca Acad\u00e9mica");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Universidad Tecnol\u00f3gica de Panam\u00e1  |  Administrador: "
                + admin.getNombre() + "  (" + admin.getNivelAcceso() + ")");
        subtitulo.setFont(Estilo.FUENTE);
        subtitulo.setForeground(new Color(0xBFD7EA));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Estilo.PRIMARIO);
        encabezado.setBorder(new EmptyBorder(14, 20, 14, 20));
        encabezado.add(textos, BorderLayout.WEST);
        return encabezado;
    }

    private JPanel crearPanelLog() {
        areaLog.setEditable(false);
        areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaLog.setBackground(new Color(0x1E2A38));
        areaLog.setForeground(new Color(0xD5F5E3));
        areaLog.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scroll = new JScrollPane(areaLog);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(0, 90));

        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        btnLimpiar.addActionListener(e -> areaLog.setText(""));

        JLabel titulo = new JLabel("Registro de actividad");
        titulo.setFont(Estilo.FUENTE_NEGRITA);
        titulo.setForeground(Estilo.PRIMARIO);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(titulo, BorderLayout.WEST);
        barra.add(btnLimpiar, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Estilo.FONDO);
        panel.setBorder(new EmptyBorder(6, 14, 12, 14));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Las clases del dominio informan con System.out.println. Aqui esa salida se
     * redirige al panel "Registro de actividad", asi no hace falta cambiarlas.
     */
    private void crearRegistroActividad() {
        OutputStream destino = new OutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            @Override
            public void write(int b) {
                buffer.write(b);
                if (b == '\n') {
                    flush();
                }
            }

            @Override
            public void flush() {
                if (buffer.size() == 0) {
                    return;
                }
                final String texto = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
                buffer.reset();
                SwingUtilities.invokeLater(() -> {
                    areaLog.append(texto);
                    areaLog.setCaretPosition(areaLog.getDocument().getLength());
                });
            }
        };
        System.setOut(new PrintStream(destino, true, StandardCharsets.UTF_8));
    }
}

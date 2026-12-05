package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import utp.Ac.Pa.sistema.App;
import utp.Ac.Pa.sistema.domain.Libro;

/** Pestana "Libros": formulario de registro (opcion 1) y catalogo con buscador (opcion 5). */
public class PanelLibros extends PanelBase {

    private final JTextField txtIsbn = Estilo.campo(16);
    private final JTextField txtTitulo = Estilo.campo(16);
    private final JTextField txtAnio = Estilo.campo(16);
    private final JTextField txtPaginas = Estilo.campo(16);
    private final JTextField txtUbicacion = Estilo.campo(16);
    private final JTextField txtEjemplares = Estilo.campo(16);
    private final JTextField txtAutor = Estilo.campo(16);
    private final JTextField txtEditorial = Estilo.campo(16);
    private final JTextField txtWeb = Estilo.campo(16);
    private final JTextField txtCategoria = Estilo.campo(16);

    private final DefaultTableModel modelo = Estilo.modelo(
            "ISBN", "Titulo", "Autor", "Editorial", "Categoria", "A\u00f1o", "Pags.", "Ubicacion", "Ejemplares", "Disponible");
    private final JTable tabla = Estilo.tabla(modelo);
    private final TableRowSorter<DefaultTableModel> ordenador = new TableRowSorter<>(modelo);
    private final JTextField txtBuscar = Estilo.campo(20);
    private final JLabel lblTotal = Estilo.etiqueta("");

    public PanelLibros(App app) {
        super(app);
        tabla.setRowSorter(ordenador);
        Estilo.anchos(tabla, 120, 190, 150, 110, 100, 60, 60, 100, 90, 90);
        add(conDesplazamiento(crearFormulario()), BorderLayout.WEST);
        add(crearCatalogo(), BorderLayout.CENTER);
        refrescar();
    }

    private JPanel crearFormulario() {
        JPanel tarjeta = Estilo.tarjeta("Registrar nuevo libro");
        tarjeta.setLayout(new GridBagLayout());

        Estilo.fila(tarjeta, 0, "ISBN *", txtIsbn);
        Estilo.fila(tarjeta, 1, "Titulo *", txtTitulo);
        Estilo.fila(tarjeta, 2, "A\u00f1o de publicacion *", txtAnio);
        Estilo.fila(tarjeta, 3, "Numero de paginas *", txtPaginas);
        Estilo.fila(tarjeta, 4, "Ubicacion", txtUbicacion);
        Estilo.fila(tarjeta, 5, "Ejemplares *", txtEjemplares);
        Estilo.fila(tarjeta, 6, "Autor", txtAutor);
        Estilo.fila(tarjeta, 7, "Editorial", txtEditorial);
        Estilo.fila(tarjeta, 8, "Sitio web editorial", txtWeb);
        Estilo.fila(tarjeta, 9, "Categoria", txtCategoria);

        JButton btnRegistrar = Estilo.boton("Registrar libro", Estilo.EXITO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        btnRegistrar.addActionListener(e -> registrar());
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnLimpiar);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 10;
        g.gridwidth = 2;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new java.awt.Insets(14, 4, 0, 4);
        tarjeta.add(botones, g);

        JLabel nota = Estilo.etiqueta("* Campos obligatorios");
        nota.setForeground(Estilo.NEUTRO);
        g.gridy = 11;
        g.weighty = 0;
        g.insets = new java.awt.Insets(0, 4, 0, 4);
        tarjeta.add(nota, g);
        return tarjeta;
    }

    private JPanel crearCatalogo() {
        JPanel tarjeta = Estilo.tarjeta("Catalogo de libros");
        tarjeta.setLayout(new BorderLayout(0, 8));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta("Buscar:"));
        barra.add(txtBuscar);
        barra.add(lblTotal);
        txtBuscar.setToolTipText("Escriba parte del titulo, autor, ISBN, editorial o categoria");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(Estilo.desplazable(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    private void filtrar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }
    }

    private void registrar() {
        try {
            int anio = leerEntero(txtAnio, "A\u00f1o de publicacion");
            int paginas = leerEntero(txtPaginas, "Numero de paginas");
            int ejemplares = leerEntero(txtEjemplares, "Ejemplares");

            app.agregarLibro(txtIsbn.getText().trim(), txtTitulo.getText().trim(), anio, paginas,
                    txtUbicacion.getText().trim(), ejemplares, txtAutor.getText().trim(),
                    txtEditorial.getText().trim(), txtWeb.getText().trim(), txtCategoria.getText().trim());

            JOptionPane.showMessageDialog(this, "Libro registrado con exito.", "Registro", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            refrescar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos no validos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiar() {
        for (JTextField t : new JTextField[]{txtIsbn, txtTitulo, txtAnio, txtPaginas, txtUbicacion,
                txtEjemplares, txtAutor, txtEditorial, txtWeb, txtCategoria}) {
            t.setText("");
        }
        txtIsbn.requestFocusInWindow();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Libro l : app.getListaLibros()) {
            modelo.addRow(new Object[]{
                    l.getIsbn(), l.getTitulo(),
                    l.getAutor() != null ? l.getAutor().getNombre() : "-",
                    l.getEditorial() != null ? l.getEditorial().getNombre() : "-",
                    l.getCategoria() != null ? l.getCategoria().getNombre() : "-",
                    l.getAnioPublicacion(), l.getNumeroPaginas(), l.getUbicacion(),
                    l.getEjemplaresDisponibles(), l.isDisponible() ? "Si" : "No"});
        }
        lblTotal.setText("   Total de libros: " + app.getListaLibros().size());
    }
}

package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import utp.Ac.Pa.sistema.App;
import utp.Ac.Pa.sistema.domain.Usuario;

/** Pestana "Usuarios": formulario de registro (opcion 2) y listado de usuarios. */
public class PanelUsuarios extends PanelBase {

    private final JTextField txtId = Estilo.campo(16);
    private final JTextField txtNombre = Estilo.campo(16);
    private final JTextField txtCorreo = Estilo.campo(16);
    private final JTextField txtTelefono = Estilo.campo(16);
    private final JTextField txtDireccion = Estilo.campo(16);
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Estudiante", "Docente", "Administrativo"});

    private final DefaultTableModel modelo = Estilo.modelo(
            "ID", "Nombre", "Correo", "Telefono", "Direccion", "Tipo", "Estado", "Prestamos", "Registro");
    private final JTable tabla = Estilo.tabla(modelo);
    private final JLabel lblTotal = Estilo.etiqueta("");

    public PanelUsuarios(App app) {
        super(app);
        cmbTipo.setFont(Estilo.FUENTE);
        Estilo.anchos(tabla, 55, 140, 200, 85, 120, 90, 80, 70, 85);
        add(conDesplazamiento(crearFormulario()), BorderLayout.WEST);
        add(crearListado(), BorderLayout.CENTER);
        refrescar();
        limpiar();
    }

    private JPanel crearFormulario() {
        JPanel tarjeta = Estilo.tarjeta("Registrar nuevo usuario");
        tarjeta.setLayout(new GridBagLayout());

        Estilo.fila(tarjeta, 0, "ID usuario *", txtId);
        Estilo.fila(tarjeta, 1, "Nombre completo *", txtNombre);
        Estilo.fila(tarjeta, 2, "Correo *", txtCorreo);
        Estilo.fila(tarjeta, 3, "Telefono", txtTelefono);
        Estilo.fila(tarjeta, 4, "Direccion", txtDireccion);
        Estilo.fila(tarjeta, 5, "Tipo", cmbTipo);

        JButton btnRegistrar = Estilo.boton("Registrar usuario", Estilo.EXITO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        btnRegistrar.addActionListener(e -> registrar());
        btnLimpiar.addActionListener(e -> limpiar());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnLimpiar);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 6;
        g.gridwidth = 2;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(14, 4, 0, 4);
        tarjeta.add(botones, g);

        JLabel nota = Estilo.etiqueta("* Campos obligatorios");
        nota.setForeground(Estilo.NEUTRO);
        g.gridy = 7;
        g.weighty = 0;
        g.insets = new Insets(0, 4, 0, 4);
        tarjeta.add(nota, g);
        return tarjeta;
    }

    private JPanel crearListado() {
        JPanel tarjeta = Estilo.tarjeta("Usuarios registrados");
        tarjeta.setLayout(new BorderLayout(0, 8));
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(lblTotal);
        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(Estilo.desplazable(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    private void registrar() {
        try {
            app.agregarUsuario(txtId.getText().trim(), txtNombre.getText().trim(), txtCorreo.getText().trim(),
                    txtTelefono.getText().trim(), txtDireccion.getText().trim(), (String) cmbTipo.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Usuario registrado con exito.", "Registro", JOptionPane.INFORMATION_MESSAGE);
            limpiar();
            refrescar();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos no validos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limpiar() {
        for (JTextField t : new JTextField[]{txtId, txtNombre, txtCorreo, txtTelefono, txtDireccion}) {
            t.setText("");
        }
        // Sugerencia de ID para ahorrar trabajo; se puede cambiar.
        txtId.setText(String.format("U%03d", app.getListaUsuarios().size() + 1));
        cmbTipo.setSelectedIndex(0);
        txtNombre.requestFocusInWindow();
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Usuario u : app.getListaUsuarios()) {
            modelo.addRow(new Object[]{
                    u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getTelefono(), u.getDireccion(),
                    u.getTipoUsuario(), u.getEstado(), u.consultarHistorial().size(), fecha(u.getFechaRegistro())});
        }
        lblTotal.setText("Total de usuarios: " + app.getListaUsuarios().size());
    }
}

package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import utp.Ac.Pa.sistema.App;
import utp.Ac.Pa.sistema.domain.Devolucion;
import utp.Ac.Pa.sistema.domain.Libro;
import utp.Ac.Pa.sistema.domain.Prestamo;
import utp.Ac.Pa.sistema.domain.Usuario;

/** Pestana "Prestamos": solicitar prestamo (opcion 3) y registrar devolucion (opcion 4). */
public class PanelPrestamos extends PanelBase {

    private final JComboBox<Usuario> cmbUsuarios = new JComboBox<>();
    private final JComboBox<Libro> cmbLibros = new JComboBox<>();
    private final JCheckBox chkSoloEnCurso = new JCheckBox("Mostrar solo prestamos en curso");

    private final DefaultTableModel modelo = Estilo.modelo(
            "ID", "Libro", "Usuario", "Inicio", "Vence", "Estado", "Monto pendiente");
    private final JTable tabla = Estilo.tabla(modelo);
    // Misma posicion que las filas del modelo: permite saber que Prestamo es cada fila.
    private final List<Prestamo> filas = new ArrayList<>();

    public PanelPrestamos(App app) {
        super(app);
        cmbUsuarios.setFont(Estilo.FUENTE);
        Estilo.anchos(tabla, 70, 220, 150, 90, 90, 90, 110);
        cmbLibros.setFont(Estilo.FUENTE);
        chkSoloEnCurso.setFont(Estilo.FUENTE);
        chkSoloEnCurso.setOpaque(false);
        chkSoloEnCurso.addActionListener(e -> refrescar());

        add(crearSolicitud(), BorderLayout.NORTH);
        add(crearListado(), BorderLayout.CENTER);
        refrescar();
    }

    private JPanel crearSolicitud() {
        JPanel tarjeta = Estilo.tarjeta("Solicitar un prestamo");
        tarjeta.setLayout(new GridBagLayout());

        JButton btnPrestar = Estilo.boton("Registrar prestamo", Estilo.EXITO);
        btnPrestar.addActionListener(e -> solicitar());

        // Los combos se estiran con la ventana y el boton siempre queda visible a la derecha.
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;

        g.gridx = 0; g.weightx = 0;
        tarjeta.add(Estilo.etiqueta("Usuario:"), g);
        g.gridx = 1; g.weightx = 0.4;
        tarjeta.add(cmbUsuarios, g);
        g.gridx = 2; g.weightx = 0;
        tarjeta.add(Estilo.etiqueta("Libro:"), g);
        g.gridx = 3; g.weightx = 0.6;
        tarjeta.add(cmbLibros, g);
        g.gridx = 4; g.weightx = 0;
        tarjeta.add(btnPrestar, g);
        return tarjeta;
    }

    private JPanel crearListado() {
        JPanel tarjeta = Estilo.tarjeta("Prestamos registrados");
        tarjeta.setLayout(new BorderLayout(0, 8));

        JButton btnDevolver = Estilo.boton("Registrar devolucion del prestamo seleccionado", Estilo.ACENTO);
        btnDevolver.addActionListener(e -> devolver());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barra.setOpaque(false);
        barra.add(btnDevolver);
        barra.add(chkSoloEnCurso);

        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(Estilo.desplazable(tabla), BorderLayout.CENTER);
        return tarjeta;
    }

    private void solicitar() {
        Usuario u = (Usuario) cmbUsuarios.getSelectedItem();
        Libro l = (Libro) cmbLibros.getSelectedItem();
        if (u == null || l == null) {
            avisar("Seleccione un usuario y un libro. Si las listas estan vacias, registrelos primero.");
            return;
        }
        if (!"ACTIVO".equalsIgnoreCase(u.getEstado())) {
            avisar("El usuario " + u.getNombre() + " esta " + u.getEstado()
                    + " y no puede solicitar prestamos.\nDebe pagar su penalizacion en la pestana \"Monto pendiente\".");
            return;
        }
        if (!l.isDisponible()) {
            avisar("No quedan ejemplares disponibles de \"" + l.getTitulo() + "\".");
            return;
        }

        Prestamo p = app.registrarPrestamo(u, l);
        if (p == null) {
            avisar("No se pudo registrar el prestamo.");
            return;
        }
        informar("Prestamo registrado.\n\nID: " + p.getIdPrestamo()
                + "\nFecha limite de devolucion: " + fecha(p.getFechaDevolucionEsperada()));
        refrescar();
    }

    private void devolver() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            avisar("Seleccione primero un prestamo de la tabla.");
            return;
        }
        Prestamo p = filas.get(tabla.convertRowIndexToModel(fila));
        if (!"EN_CURSO".equals(p.getEstado())) {
            informar("Este prestamo ya fue devuelto.");
            return;
        }

        String obs = JOptionPane.showInputDialog(this, "Observaciones sobre el libro (opcional):",
                "Registrar devolucion", JOptionPane.QUESTION_MESSAGE);
        if (obs == null) {
            return; // el usuario cancelo
        }
        obs = obs.trim();
        if (obs.isEmpty()) {
            obs = "Sin observaciones";
        }

        Devolucion d = app.registrarDevolucion(p, obs);
        String mensaje = "Devolucion procesada.\n\nDias de retraso: " + d.getDiasRetraso()
                + "\nObservaciones: " + d.getObservacion();
        if (d.requierePenalizacion()) {
            mensaje += "\n\nSe genero una PENALIZACION de " + dinero(p.getMontoPendiente())
                    + " y el usuario quedo SUSPENDIDO hasta que la pague.";
        }
        informar(mensaje);
        refrescar();
    }

    @Override
    public void refrescar() {
        // Combos: se vuelven a llenar conservando la seleccion si todavia existe.
        Object usuarioElegido = cmbUsuarios.getSelectedItem();
        Object libroElegido = cmbLibros.getSelectedItem();
        cmbUsuarios.removeAllItems();
        for (Usuario u : app.getListaUsuarios()) {
            cmbUsuarios.addItem(u);
        }
        cmbLibros.removeAllItems();
        for (Libro l : app.getListaLibros()) {
            cmbLibros.addItem(l);
        }
        if (usuarioElegido != null) cmbUsuarios.setSelectedItem(usuarioElegido);
        if (libroElegido != null) cmbLibros.setSelectedItem(libroElegido);

        // Tabla de prestamos.
        modelo.setRowCount(0);
        filas.clear();
        for (Prestamo p : app.getListaPrestamos()) {
            if (chkSoloEnCurso.isSelected() && !"EN_CURSO".equals(p.getEstado())) {
                continue;
            }
            filas.add(p);
            modelo.addRow(new Object[]{
                    p.getIdPrestamo(), p.getLibro().getTitulo(), p.getUsuario().getNombre(),
                    fecha(p.getFechaInicio()), fecha(p.getFechaDevolucionEsperada()),
                    p.getEstado(), dinero(p.getMontoPendiente())});
        }
    }
}

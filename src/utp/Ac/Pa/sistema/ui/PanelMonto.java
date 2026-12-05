package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import utp.Ac.Pa.sistema.App;
import utp.Ac.Pa.sistema.domain.Penalizacion;
import utp.Ac.Pa.sistema.domain.Prestamo;
import utp.Ac.Pa.sistema.domain.Usuario;

/** Pestana "Monto pendiente": consulta de lo que debe un usuario (opcion 7) y pago de penalizaciones. */
public class PanelMonto extends PanelBase {

    private final JComboBox<Usuario> cmbUsuarios = new JComboBox<>();
    private final JLabel lblEstado = Estilo.etiqueta("");
    private final JLabel lblTotal = new JLabel("");

    private final DefaultTableModel modeloPrestamos = Estilo.modelo("ID", "Libro", "Estado", "Vence", "Monto pendiente");
    private final JTable tablaPrestamos = Estilo.tabla(modeloPrestamos);

    private final DefaultTableModel modeloPenalizaciones = Estilo.modelo("ID", "Motivo", "Monto", "Fecha", "Estado");
    private final JTable tablaPenalizaciones = Estilo.tabla(modeloPenalizaciones);
    private final List<Penalizacion> filasPenalizaciones = new ArrayList<>();

    private boolean cargando = false;

    public PanelMonto(App app) {
        super(app);
        cmbUsuarios.setFont(Estilo.FUENTE);
        Estilo.anchos(tablaPrestamos, 70, 260, 100, 100, 120);
        Estilo.anchos(tablaPenalizaciones, 80, 220, 100, 100, 100);
        cmbUsuarios.addActionListener(e -> {
            if (!cargando) {
                mostrarDatos();
            }
        });
        lblTotal.setFont(Estilo.FUENTE_TITULO);
        lblTotal.setForeground(Estilo.PELIGRO);

        add(crearSeleccion(), BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 12));
        centro.setOpaque(false);
        centro.add(crearTarjetaPrestamos());
        centro.add(crearTarjetaPenalizaciones());
        add(centro, BorderLayout.CENTER);

        refrescar();
    }

    private JPanel crearSeleccion() {
        JPanel tarjeta = Estilo.tarjeta("Consultar usuario");
        tarjeta.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        tarjeta.add(Estilo.etiqueta("Usuario:"));
        tarjeta.add(cmbUsuarios);
        tarjeta.add(lblEstado);
        return tarjeta;
    }

    private JPanel crearTarjetaPrestamos() {
        JPanel tarjeta = Estilo.tarjeta("Prestamos del usuario");
        tarjeta.setLayout(new BorderLayout(0, 8));
        tarjeta.add(Estilo.desplazable(tablaPrestamos), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.add(lblTotal);
        tarjeta.add(pie, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearTarjetaPenalizaciones() {
        JPanel tarjeta = Estilo.tarjeta("Penalizaciones del usuario");
        tarjeta.setLayout(new BorderLayout(0, 8));

        JButton btnPagar = Estilo.boton("Pagar penalizacion seleccionada", Estilo.EXITO);
        btnPagar.addActionListener(e -> pagar());
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barra.setOpaque(false);
        barra.add(btnPagar);

        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(Estilo.desplazable(tablaPenalizaciones), BorderLayout.CENTER);
        return tarjeta;
    }

    private void pagar() {
        int fila = tablaPenalizaciones.getSelectedRow();
        if (fila < 0) {
            avisar("Seleccione primero una penalizacion de la tabla.");
            return;
        }
        Penalizacion pen = filasPenalizaciones.get(tablaPenalizaciones.convertRowIndexToModel(fila));
        if (pen.isPagada()) {
            informar("Esta penalizacion ya fue pagada.");
            return;
        }
        pen.pagar();
        informar("Penalizacion pagada. El usuario " + pen.getUsuario().getNombre() + " quedo habilitado de nuevo.");
        mostrarDatos();
    }

    private void mostrarDatos() {
        modeloPrestamos.setRowCount(0);
        modeloPenalizaciones.setRowCount(0);
        filasPenalizaciones.clear();

        Usuario u = (Usuario) cmbUsuarios.getSelectedItem();
        if (u == null) {
            lblEstado.setText("");
            lblTotal.setText("");
            return;
        }
        lblEstado.setText("   Estado del usuario: " + u.getEstado());

        // Prestamos en curso acumulan retraso a diario; los finalizados ya quedaron como penalizacion.
        double total = 0;
        for (Prestamo p : u.consultarHistorial()) {
            double monto = p.getMontoPendiente();
            if ("EN_CURSO".equals(p.getEstado())) {
                total += monto;
            }
            modeloPrestamos.addRow(new Object[]{
                    p.getIdPrestamo(), p.getLibro().getTitulo(), p.getEstado(),
                    fecha(p.getFechaDevolucionEsperada()), dinero(monto)});
        }

        for (Penalizacion pen : app.getListaPenalizaciones()) {
            if (pen.getUsuario() != u) {
                continue;
            }
            if (!pen.isPagada()) {
                total += pen.getMonto();
            }
            filasPenalizaciones.add(pen);
            modeloPenalizaciones.addRow(new Object[]{
                    pen.getIdPenalizacion(), pen.getMotivo(), dinero(pen.getMonto()),
                    fecha(pen.getFechaPenalizacion()), pen.isPagada() ? "PAGADA" : "PENDIENTE"});
        }
        lblTotal.setText("TOTAL PENDIENTE DE PAGO: " + dinero(total));
    }

    @Override
    public void refrescar() {
        cargando = true;
        Object elegido = cmbUsuarios.getSelectedItem();
        cmbUsuarios.removeAllItems();
        for (Usuario u : app.getListaUsuarios()) {
            cmbUsuarios.addItem(u);
        }
        if (elegido != null) {
            cmbUsuarios.setSelectedItem(elegido);
        }
        cargando = false;
        mostrarDatos();
    }
}

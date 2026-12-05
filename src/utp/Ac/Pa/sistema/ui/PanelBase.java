package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import utp.Ac.Pa.sistema.App;

/** Base comun de las pestanas: guarda la referencia a App y ofrece utilidades. */
public abstract class PanelBase extends JPanel {

    protected final App app;

    protected PanelBase(App app) {
        this.app = app;
        setLayout(new BorderLayout(12, 12));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(14, 14, 14, 14));
    }

    /** Envuelve un formulario en un scroll: si la ventana es baja, se puede desplazar en vez de cortarse. */
    protected static JScrollPane conDesplazamiento(JPanel formulario) {
        JScrollPane sp = new JScrollPane(formulario,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setPreferredSize(new Dimension(350, 0));
        return sp;
    }

    /** Vuelve a cargar los datos mostrados en la pestana. */
    public abstract void refrescar();

    protected static String fecha(Date d) {
        return new SimpleDateFormat("dd/MM/yyyy").format(d);
    }

    protected static String dinero(double monto) {
        return String.format(Locale.US, "$%.2f", monto);
    }

    /** Lee un numero entero de un campo; si no es valido lanza IllegalArgumentException. */
    protected static int leerEntero(JTextField campo, String nombreCampo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo \"" + nombreCampo + "\" debe ser un numero entero.");
        }
    }

    protected void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Atencion", JOptionPane.WARNING_MESSAGE);
    }

    protected void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Informacion", JOptionPane.INFORMATION_MESSAGE);
    }
}

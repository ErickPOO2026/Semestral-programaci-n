package utp.Ac.Pa.sistema.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import utp.Ac.Pa.sistema.App;

/** Pestana "Reportes": genera los reportes (opcion 6) y los muestra en pantalla. */
public class PanelReportes extends PanelBase {

    private final JTextArea areaReporte = new JTextArea();

    public PanelReportes(App app) {
        super(app);

        areaReporte.setEditable(false);
        areaReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaReporte.setForeground(Estilo.TEXTO);
        areaReporte.setBackground(Color.WHITE);
        areaReporte.setBorder(new EmptyBorder(10, 12, 10, 12));
        areaReporte.setText("Presione \"Generar reportes\" para ver el resumen de libros mas prestados\n"
                + "y las estadisticas por editorial.");

        JButton btnGenerar = Estilo.boton("Generar reportes", Estilo.ACENTO);
        JButton btnLimpiar = Estilo.boton("Limpiar", Estilo.NEUTRO);
        btnGenerar.addActionListener(e -> generar());
        btnLimpiar.addActionListener(e -> areaReporte.setText(""));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setOpaque(false);
        barra.add(btnGenerar);
        barra.add(btnLimpiar);

        JPanel tarjeta = Estilo.tarjeta("Reportes del sistema");
        tarjeta.setLayout(new BorderLayout(0, 8));
        tarjeta.add(barra, BorderLayout.NORTH);
        tarjeta.add(Estilo.desplazable(areaReporte), BorderLayout.CENTER);
        add(tarjeta, BorderLayout.CENTER);
    }

    /**
     * Los reportes escriben con System.out. Para mostrarlos en esta pantalla se
     * captura esa salida un momento y luego se restaura la anterior.
     */
    private void generar() {
        PrintStream anterior = System.out;
        ByteArrayOutputStream captura = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(captura, true, StandardCharsets.UTF_8));
            app.generarReporte();
        } finally {
            System.out.flush();
            System.setOut(anterior);
        }
        areaReporte.setText(new String(captura.toByteArray(), StandardCharsets.UTF_8));
        areaReporte.setCaretPosition(0);
    }

    @Override
    public void refrescar() {
        // Los reportes se generan solo cuando el usuario lo pide.
    }
}

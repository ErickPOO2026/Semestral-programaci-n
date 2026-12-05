package utp.Ac.Pa.sistema.domain;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class Reporte {
    private final String idReporte;
    private final Date fechaGeneracion;
    private final String tipoReporte;
    private final Administrador generadoPor;

    public Reporte(String idReporte, String tipoReporte, Administrador generadoPor) {
        this.idReporte = idReporte;
        this.tipoReporte = tipoReporte;
        this.generadoPor = generadoPor;
        this.fechaGeneracion = new Date();
    }

    private void imprimirPie() {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fechaGeneracion);
        System.out.println("Generado por: " + generadoPor.getNombre() + " | " + fecha);
    }

    public void generarLibrosMasPrestados(List<Prestamo> prestamos) {
        System.out.println("\n--- REPORTE: LIBROS MAS PRESTADOS ---");
        System.out.println("Total de prestamos procesados: " + prestamos.size());
        for (Prestamo p : prestamos) {
            System.out.println("- " + p.getLibro().getTitulo() + " (Prestado a: " + p.getUsuario().getNombre() + ")");
        }
        imprimirPie();
    }

    public void generarEstadisticasPorEditorial(List<Libro> libros) {
        System.out.println("\n--- REPORTE: ESTADISTICAS POR EDITORIAL ---");
        System.out.println("Total de titulos en acervo: " + libros.size());
        for (Libro l : libros) {
            String editorial = l.getEditorial() != null ? l.getEditorial().getNombre() : "Sin editorial";
            System.out.println("- Editorial: " + editorial + " | Libro: " + l.getTitulo());
        }
        imprimirPie();
    }

    public Administrador getGeneradoPor() { return generadoPor; }
    public String getIdReporte() { return idReporte; }
    public String getTipoReporte() { return tipoReporte; }
    public Date getFechaGeneracion() { return fechaGeneracion; }

    @Override
    public String toString() {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fechaGeneracion);
        return idReporte + " - " + tipoReporte + " (" + fecha + ")";
    }
}

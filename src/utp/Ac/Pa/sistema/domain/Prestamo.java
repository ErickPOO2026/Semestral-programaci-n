package utp.Ac.Pa.sistema.domain;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Prestamo {
    // Tarifa que se cobra por cada dia de retraso.
    public static final double TARIFA_DIARIA_RETRASO = 1.50;
    private static final long MS_POR_DIA = 1000L * 60 * 60 * 24;

    private final String idPrestamo;
    private final Date fechaInicio;
    private final Date fechaDevolucionEsperada;
    private String estado;
    private double montoPendiente;
    private final Usuario usuario;
    private final Libro libro;

    public Prestamo(String idPrestamo, Date fechaInicio, Date fechaDevolucionEsperada, Usuario usuario, Libro libro) {
        this.idPrestamo = idPrestamo;
        this.fechaInicio = fechaInicio;
        this.fechaDevolucionEsperada = fechaDevolucionEsperada;
        this.usuario = usuario;
        this.libro = libro;
        this.estado = "EN_CURSO";
        this.montoPendiente = 0.0;
    }

    public Devolucion registrarDevolucion() {
        return registrarDevolucion("Sin observaciones");
    }

    // Devuelve null si el prestamo ya habia sido finalizado.
    public Devolucion registrarDevolucion(String observacion) {
        if (!"EN_CURSO".equals(estado)) {
            return null;
        }
        this.estado = "FINALIZADO";
        this.libro.devolver();
        Date fechaEntregaReal = new Date();
        String idDev = "DEV" + idPrestamo;
        Devolucion d = new Devolucion(idDev, fechaEntregaReal, this, observacion);
        // El monto queda fijado con los dias de retraso de la devolucion.
        this.montoPendiente = d.getDiasRetraso() * TARIFA_DIARIA_RETRASO;
        return d;
    }

    public boolean esVencido() {
        Date ahora = new Date();
        return ahora.after(fechaDevolucionEsperada) && "EN_CURSO".equals(estado);
    }

    // Mientras el prestamo sigue en curso, recalcula el monto con los dias de retraso a hoy.
    // Si ya fue finalizado, conserva el monto fijado al devolver.
    public double calcularMontoPendiente() {
        if ("EN_CURSO".equals(estado)) {
            long diff = new Date().getTime() - fechaDevolucionEsperada.getTime();
            int diasRetraso = diff > 0 ? (int) (diff / MS_POR_DIA) : 0;
            this.montoPendiente = diasRetraso * TARIFA_DIARIA_RETRASO;
        }
        return montoPendiente;
    }

    // Siempre devuelve el monto actualizado, para que el usuario lo vea cuando quiera.
    public double getMontoPendiente() {
        return calcularMontoPendiente();
    }

    public String getIdPrestamo() { return idPrestamo; }
    public Date getFechaInicio() { return fechaInicio; }
    public Date getFechaDevolucionEsperada() { return fechaDevolucionEsperada; }
    public String getEstado() { return estado; }
    public Usuario getUsuario() { return usuario; }
    public Libro getLibro() { return libro; }

    @Override
    public String toString() {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy");
        return idPrestamo + " - " + libro.getTitulo() + " - " + usuario.getNombre()
                + " (vence: " + f.format(fechaDevolucionEsperada) + ", " + estado + ")";
    }
}

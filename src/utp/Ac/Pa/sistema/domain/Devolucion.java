package utp.Ac.Pa.sistema.domain;

import java.util.Date;

public class Devolucion {
    private final String idDevolucion;
    private final Date fechaEntrega;
    private final int diasRetraso;
    private String observacion;
    private final Prestamo prestamo;

    public Devolucion(String idDevolucion, Date fechaEntrega, Prestamo prestamo) {
        this(idDevolucion, fechaEntrega, prestamo, "Sin observaciones");
    }

    public Devolucion(String idDevolucion, Date fechaEntrega, Prestamo prestamo, String observacion) {
        this.idDevolucion = idDevolucion;
        this.fechaEntrega = fechaEntrega;
        this.prestamo = prestamo;
        this.observacion = observacion;
        this.diasRetraso = calcularDiasRetraso();
    }

    public int calcularDiasRetraso() {
        long diff = fechaEntrega.getTime() - prestamo.getFechaDevolucionEsperada().getTime();
        if (diff <= 0) return 0;
        return (int) (diff / (1000 * 60 * 60 * 24));
    }

    public boolean requierePenalizacion() {
        return diasRetraso > 0;
    }

    public int getDiasRetraso() { return diasRetraso; }
    public String getIdDevolucion() { return idDevolucion; }
    public Date getFechaEntrega() { return fechaEntrega; }
    public Prestamo getPrestamo() { return prestamo; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    @Override
    public String toString() {
        return "Devolucion " + idDevolucion + " - retraso: " + diasRetraso + " dia(s)";
    }
}

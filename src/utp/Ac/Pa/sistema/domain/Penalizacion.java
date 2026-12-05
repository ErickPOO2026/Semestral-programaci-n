package utp.Ac.Pa.sistema.domain;

import java.util.Date;

public class Penalizacion {
    private final String idPenalizacion;
    private final double monto;
    private final String motivo;
    private final Date fechaPenalizacion;
    private boolean pagada;
    private final Usuario usuario;

    public Penalizacion(String idPenalizacion, double monto, String motivo, Usuario usuario) {
        this.idPenalizacion = idPenalizacion;
        this.monto = monto;
        this.motivo = motivo;
        this.usuario = usuario;
        this.fechaPenalizacion = new Date();
        this.pagada = false;
        this.usuario.setEstado("SUSPENDIDO");
    }

    public void pagar() {
        this.pagada = true;
        this.usuario.setEstado("ACTIVO");
        System.out.println("[OK] Penalizacion " + idPenalizacion + " pagada. Usuario habilitado.");
    }

    public boolean isPagada() { return pagada; }
    public double getMonto() { return monto; }
    public String getIdPenalizacion() { return idPenalizacion; }
    public Date getFechaPenalizacion() { return fechaPenalizacion; }
    public String getMotivo() { return motivo; }
    public Usuario getUsuario() { return usuario; }

    @Override
    public String toString() {
        return idPenalizacion + " - B/. " + String.format("%.2f", monto) + " - " + motivo
                + " (" + (pagada ? "PAGADA" : "PENDIENTE") + ")";
    }
}

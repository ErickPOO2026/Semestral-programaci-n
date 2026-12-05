package utp.Ac.Pa.sistema.domain;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Usuario {
    // Contador compartido por todos los usuarios para que cada ID de prestamo sea unico.
    private static int contadorPrestamos = 0;

    private final String idUsuario;
    private final String nombre;
    private final String correo;
    private final String telefono;
    private final String direccion;
    private final String tipoUsuario;
    private String estado;
    private final Date fechaRegistro;
    private final List<Prestamo> historialPrestamos;

    public Usuario(String idUsuario, String nombre, String correo, String telefono, String direccion, String tipoUsuario) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.tipoUsuario = tipoUsuario;
        this.estado = "ACTIVO";
        this.fechaRegistro = new Date();
        this.historialPrestamos = new ArrayList<>();
    }

    public Prestamo solicitarPrestamo(Libro libro) {
        if (!"ACTIVO".equalsIgnoreCase(estado)) {
            System.out.println("[!] El usuario se encuentra sancionado o inactivo.");
            return null;
        }
        if (!libro.isDisponible()) {
            System.out.println("[!] El libro solicitado no esta disponible.");
            return null;
        }

        if (libro.prestar()) {
            Date inicio = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(inicio);
            cal.add(Calendar.DAY_OF_MONTH, 7);
            Date esperada = cal.getTime();

            String idPrestamo = "PRES" + (++contadorPrestamos);
            Prestamo prestamo = new Prestamo(idPrestamo, inicio, esperada, this, libro);
            historialPrestamos.add(prestamo);
            return prestamo;
        }
        return null;
    }

    public List<Prestamo> consultarHistorial() {
        return historialPrestamos;
    }

    public String getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getDireccion() { return direccion; }
    public String getTipoUsuario() { return tipoUsuario; }
    public Date getFechaRegistro() { return fechaRegistro; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return idUsuario + " - " + nombre + " (" + tipoUsuario + ", " + estado + ")";
    }
}

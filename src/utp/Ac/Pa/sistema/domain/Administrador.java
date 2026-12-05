package utp.Ac.Pa.sistema.domain;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Administrador {
    private final String idAdmin;
    private final String nombre;
    private final String correo;
    private final String telefono;
    private final String nivelAcceso;
    private final Date fechaRegistro;

    public Administrador(String idAdmin, String nombre, String correo, String telefono, String nivelAcceso) {
        this.idAdmin = idAdmin;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.nivelAcceso = nivelAcceso;
        this.fechaRegistro = new Date();
    }

    public void registrarLibro(Libro libro) {
        System.out.println("Admin " + nombre + " registro el libro: " + libro.getTitulo());
    }

    public void registrarUsuario(Usuario usuario) {
        System.out.println("Admin " + nombre + " registro al usuario: " + usuario.getNombre());
    }

    public void aplicarPenalizacion(Penalizacion p) {
        System.out.println("Admin " + nombre + " aplico penalizacion " + p.getIdPenalizacion());
    }

    public String getIdAdmin() { return idAdmin; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getNivelAcceso() { return nivelAcceso; }
    public Date getFechaRegistro() { return fechaRegistro; }

    @Override
    public String toString() {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fechaRegistro);
        return idAdmin + " - " + nombre + " (" + nivelAcceso + ") registrado el " + fecha;
    }
}

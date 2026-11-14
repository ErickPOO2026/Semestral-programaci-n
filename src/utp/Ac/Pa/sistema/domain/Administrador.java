package utp.Ac.Pa.sistema.domain;

import java.util.Date;

public class Administrador {
    private String idAdmin;
    private String nombre;
    private String correo;
    private String telefono;
    private String nivelAcceso;
    private Date fechaRegistro;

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
    public String getTelefono() { return telefono; }
    public Date getFechaRegistro() { return fechaRegistro; }
}

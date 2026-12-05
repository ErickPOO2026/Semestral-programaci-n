package utp.Ac.Pa.sistema;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import utp.Ac.Pa.sistema.domain.*;
import utp.Ac.Pa.sistema.ui.VentanaPrincipal;
import utp.Ac.Pa.sistema.utils.IOUtils;

public class App {
    private final Administrador adminPrincipal;
    private final List<Libro> listaLibros;
    private final List<Usuario> listaUsuarios;
    private final List<Prestamo> listaPrestamos;
    private final List<Penalizacion> listaPenalizaciones;

    public App() {
        this.listaLibros = new ArrayList<>();
        this.listaUsuarios = new ArrayList<>();
        this.listaPrestamos = new ArrayList<>();
        this.listaPenalizaciones = new ArrayList<>();
        this.adminPrincipal = new Administrador("A001", "Admin General", "admin@utp.ac.pa", "6000-0000", "SUPERUSER");
        cargarDatosIniciales();
    }

    // Las tildes y la enie se escriben como secuencias unicode: asi se ven bien sin importar la codificacion.
    private void cargarDatosIniciales() {
        Autor autor1 = new Autor("AUT01", "Gabriel Garc\u00eda M\u00e1rquez", "Colombiana");
        Editorial ed1 = new Editorial("ED01", "Sudamericana", "Argentina", "No registrado");
        Categoria cat1 = new Categoria("CAT01", "Literatura", "Obras literarias clasicas");

        Libro libro1 = new Libro("978-0307474728", "Cien A\u00f1os de Soledad", 1967, 471, "Estante A-3", 2, autor1, ed1, cat1);
        listaLibros.add(libro1);

        Usuario usuario1 = new Usuario("U001", "Adrian Villarreal", "adrian.villarreal@utp.ac.pa",
                "6111-1111", "Ciudad de Panam\u00e1", "Estudiante");
        listaUsuarios.add(usuario1);
    }

    // ==================== MODO CONSOLA ====================

    public void iniciarSistema() {
        IOUtils.printHeader("SISTEMA DE GESTION DE BIBLIOTECA ACADEMICA - UTP");
        boolean salir = false;

        while (!salir) {
            int opcion = IOUtils.showMenu();
            switch (opcion) {
                case 1:
                    registrarNuevoLibro();
                    break;
                case 2:
                    registrarNuevoUsuario();
                    break;
                case 3:
                    procesarPrestamo();
                    break;
                case 4:
                    procesarDevolucion();
                    break;
                case 5:
                    consultarCatalogo();
                    break;
                case 6:
                    generarReporte();
                    break;
                case 7:
                    consultarMontoPendiente();
                    break;
                case 8:
                    salir = true;
                    System.out.println("\n[+] Saliendo del sistema. Hasta luego!");
                    break;
                default:
                    System.out.println("\n[!] Opcion invalida. Intente de nuevo.");
            }
        }
    }

    private void registrarNuevoLibro() {
        IOUtils.printHeader("REGISTRO DE NUEVO LIBRO");
        String isbn = IOUtils.readString("Ingrese ISBN: ");
        String titulo = IOUtils.readString("Ingrese Titulo: ");
        int anio = IOUtils.readInt("Ingrese Anio de Publicacion: ");
        int paginas = IOUtils.readInt("Numero de Paginas: ");
        String ubicacion = IOUtils.readString("Ubicacion en la biblioteca (ej. Estante A-3): ");
        int ejemplares = IOUtils.readInt("Ejemplares disponibles: ");
        String nomAutor = IOUtils.readString("Nombre del Autor: ");
        String nomEd = IOUtils.readString("Nombre de la Editorial: ");
        String webEd = IOUtils.readString("Sitio Web de la Editorial (Enter si no tiene): ");
        String nomCat = IOUtils.readString("Categoria Tematica: ");

        try {
            agregarLibro(isbn, titulo, anio, paginas, ubicacion, ejemplares, nomAutor, nomEd, webEd, nomCat);
            System.out.println("\n[OK] Libro registrado con exito.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[!] " + e.getMessage());
        }
    }

    private void registrarNuevoUsuario() {
        IOUtils.printHeader("REGISTRO DE NUEVO USUARIO");
        String id = IOUtils.readString("ID Usuario: ");
        String nombre = IOUtils.readString("Nombre Completo: ");
        String correo = IOUtils.readString("Correo Institucional: ");
        String telefono = IOUtils.readString("Telefono: ");
        String direccion = IOUtils.readString("Direccion: ");
        String tipo = IOUtils.readString("Tipo (Estudiante/Docente): ");

        try {
            agregarUsuario(id, nombre, correo, telefono, direccion, tipo);
            System.out.println("\n[OK] Usuario registrado con exito.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n[!] " + e.getMessage());
        }
    }

    private void procesarPrestamo() {
        IOUtils.printHeader("SOLICITUD DE PRESTAMO");
        String idUsuario = IOUtils.readString("Ingrese ID del Usuario: ");
        Usuario u = buscarUsuario(idUsuario);

        if (u == null) {
            System.out.println("\n[!] Usuario no encontrado.");
            return;
        }

        String isbn = IOUtils.readString("Ingrese ISBN del Libro: ");
        Libro l = buscarLibro(isbn);

        if (l == null) {
            System.out.println("\n[!] Libro no encontrado.");
            return;
        }

        if (!l.isDisponible()) {
            System.out.println("\n[!] El libro no se encuentra disponible actualmente.");
            return;
        }

        Prestamo p = registrarPrestamo(u, l);
        if (p != null) {
            System.out.println("\n[OK] Prestamo registrado exitosamente. ID Prestamo: " + p.getIdPrestamo());
            System.out.println("    Fecha limite de devolucion: " + formatoFecha(p));
        }
    }

    private void procesarDevolucion() {
        IOUtils.printHeader("REGISTRO DE DEVOLUCION");
        String idPrestamo = IOUtils.readString("Ingrese ID de Prestamo: ");
        Prestamo p = buscarPrestamo(idPrestamo);

        if (p == null) {
            System.out.println("\n[!] Prestamo no encontrado.");
            return;
        }

        if (!"EN_CURSO".equals(p.getEstado())) {
            System.out.println("\n[!] Este prestamo ya fue devuelto.");
            return;
        }

        String obs = IOUtils.readString("Observaciones sobre el libro (Enter si no hay): ");
        if (obs.isEmpty()) obs = "Sin observaciones";

        Devolucion d = registrarDevolucion(p, obs);
        System.out.println("\n[OK] Devolucion procesada.");
        System.out.println("Dias de retraso: " + d.getDiasRetraso());
        System.out.println("Observaciones: " + d.getObservacion());

        if (d.requierePenalizacion()) {
            Penalizacion pen = listaPenalizaciones.get(listaPenalizaciones.size() - 1);
            System.out.println("[!] Se ha generado una PENALIZACION de $" + pen.getMonto() + " al usuario " + p.getUsuario().getNombre());
            System.out.println("    Fecha de penalizacion: " + new SimpleDateFormat("dd/MM/yyyy").format(pen.getFechaPenalizacion()));
        }
    }

    private void consultarCatalogo() {
        IOUtils.printHeader("CATALOGO DE LIBROS");
        if (listaLibros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }
        for (Libro l : listaLibros) {
            System.out.println("- " + l.getIsbn() + " - " + l.getTitulo()
                    + " | " + l.getNumeroPaginas() + " pags."
                    + " | Ubicacion: " + l.getUbicacion()
                    + " | Ejemplares: " + l.getEjemplaresDisponibles()
                    + " | Disponible: " + (l.isDisponible() ? "Si" : "No"));
        }
    }

    // El usuario puede ver en cualquier momento cuanto debe por cada uno de sus prestamos.
    private void consultarMontoPendiente() {
        IOUtils.printHeader("CONSULTA DE MONTO PENDIENTE");
        String idUsuario = IOUtils.readString("Ingrese ID del Usuario: ");
        Usuario u = buscarUsuario(idUsuario);

        if (u == null) {
            System.out.println("\n[!] Usuario no encontrado.");
            return;
        }

        List<Prestamo> prestamos = u.consultarHistorial();
        if (prestamos.isEmpty()) {
            System.out.println("\nEl usuario " + u.getNombre() + " no tiene prestamos registrados.");
            return;
        }

        System.out.println("\nUsuario: " + u.getNombre());
        double total = 0;
        for (Prestamo p : prestamos) {
            double monto = p.getMontoPendiente();
            total += monto;
            System.out.println(String.format(Locale.US, "- %s | %s | Estado: %s | Vence: %s | Monto pendiente: $%.2f",
                    p.getIdPrestamo(), p.getLibro().getTitulo(), p.getEstado(), formatoFecha(p), monto));
        }
        System.out.println(String.format(Locale.US, "\nTOTAL A PAGAR: $%.2f", total));
    }

    // ==================== OPERACIONES COMPARTIDAS (consola y ventana) ====================

    // Lanza IllegalArgumentException si los datos no son validos.
    public Libro agregarLibro(String isbn, String titulo, int anio, int paginas, String ubicacion,
                              int ejemplares, String nomAutor, String nomEd, String webEd, String nomCat) {
        if (isbn.isEmpty() || titulo.isEmpty()) {
            throw new IllegalArgumentException("El ISBN y el titulo son obligatorios.");
        }
        if (buscarLibro(isbn) != null) {
            throw new IllegalArgumentException("Ya existe un libro registrado con ese ISBN.");
        }
        if (anio <= 0 || paginas <= 0 || ejemplares < 0) {
            throw new IllegalArgumentException("El anio y las paginas deben ser mayores que 0, y los ejemplares no pueden ser negativos.");
        }
        if (nomAutor.isEmpty()) nomAutor = "Desconocido";
        if (nomEd.isEmpty()) nomEd = "Desconocida";
        if (nomCat.isEmpty()) nomCat = "General";
        if (webEd.isEmpty()) webEd = "No registrado";

        Autor autor = new Autor("AUT" + (System.currentTimeMillis() % 1000), nomAutor, "Desconocida");
        Editorial ed = new Editorial("ED" + (System.currentTimeMillis() % 1000), nomEd, "Desconocido", webEd);
        Categoria cat = new Categoria("CAT" + (System.currentTimeMillis() % 1000), nomCat, "General");

        Libro libro = new Libro(isbn, titulo, anio, paginas, ubicacion, ejemplares, autor, ed, cat);
        adminPrincipal.registrarLibro(libro);
        listaLibros.add(libro);
        return libro;
    }

    // Lanza IllegalArgumentException si los datos no son validos.
    public Usuario agregarUsuario(String id, String nombre, String correo, String telefono,
                                  String direccion, String tipo) {
        if (id.isEmpty() || nombre.isEmpty()) {
            throw new IllegalArgumentException("El ID y el nombre del usuario son obligatorios.");
        }
        if (buscarUsuario(id) != null) {
            throw new IllegalArgumentException("Ya existe un usuario con ese ID.");
        }
        if (!correo.contains("@")) {
            throw new IllegalArgumentException("El correo no es valido (debe contener @).");
        }
        if (tipo.isEmpty()) tipo = "Estudiante";

        Usuario usuario = new Usuario(id, nombre, correo, telefono, direccion, tipo);
        adminPrincipal.registrarUsuario(usuario);
        listaUsuarios.add(usuario);
        return usuario;
    }

    // Devuelve null si el usuario esta sancionado o el libro no tiene ejemplares.
    public Prestamo registrarPrestamo(Usuario u, Libro l) {
        Prestamo p = u.solicitarPrestamo(l);
        if (p != null) {
            listaPrestamos.add(p);
        }
        return p;
    }

    // Registra la devolucion y, si hubo retraso, genera la penalizacion automaticamente.
    public Devolucion registrarDevolucion(Prestamo p, String observacion) {
        Devolucion d = p.registrarDevolucion(observacion);
        if (d != null && d.requierePenalizacion()) {
            double monto = p.getMontoPendiente();
            Penalizacion pen = new Penalizacion("PEN" + (System.currentTimeMillis() % 1000), monto, "Devolucion tardia", p.getUsuario());
            adminPrincipal.aplicarPenalizacion(pen);
            listaPenalizaciones.add(pen);
        }
        return d;
    }

    public void generarReporte() {
        IOUtils.printHeader("GENERACION DE REPORTES");
        Reporte r = new Reporte("REP01", "General", adminPrincipal);
        r.generarLibrosMasPrestados(listaPrestamos);
        r.generarEstadisticasPorEditorial(listaLibros);
    }

    // ==================== CONSULTAS PARA LA VENTANA ====================

    public Administrador getAdminPrincipal() { return adminPrincipal; }
    public List<Libro> getListaLibros() { return Collections.unmodifiableList(listaLibros); }
    public List<Usuario> getListaUsuarios() { return Collections.unmodifiableList(listaUsuarios); }
    public List<Prestamo> getListaPrestamos() { return Collections.unmodifiableList(listaPrestamos); }
    public List<Penalizacion> getListaPenalizaciones() { return Collections.unmodifiableList(listaPenalizaciones); }

    private String formatoFecha(Prestamo p) {
        return new SimpleDateFormat("dd/MM/yyyy").format(p.getFechaDevolucionEsperada());
    }

    private Usuario buscarUsuario(String id) {
        return listaUsuarios.stream().filter(u -> u.getIdUsuario().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    private Libro buscarLibro(String isbn) {
        return listaLibros.stream().filter(l -> l.getIsbn().equalsIgnoreCase(isbn)).findFirst().orElse(null);
    }

    private Prestamo buscarPrestamo(String id) {
        return listaPrestamos.stream().filter(p -> p.getIdPrestamo().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    // Sin argumentos abre la ventana grafica. Con el argumento "consola" usa el menu de texto.
    public static void main(String[] args) {
        App app = new App();
        if (args.length > 0 && "consola".equalsIgnoreCase(args[0])) {
            app.iniciarSistema();
        } else {
            VentanaPrincipal.mostrar(app);
        }
    }
}

package utp.Ac.Pa.sistema.domain;

public class Libro {
    private final String isbn;
    private final String titulo;
    private final int anioPublicacion;
    private final int numeroPaginas;
    private final String ubicacion;
    private int ejemplaresDisponibles;
    private boolean disponible;
    private final Autor autor;
    private final Editorial editorial;
    private final Categoria categoria;

    public Libro(String isbn, String titulo, int anioPublicacion, int numeroPaginas, String ubicacion,
                 int ejemplaresDisponibles, Autor autor, Editorial editorial, Categoria categoria) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.anioPublicacion = anioPublicacion;
        this.numeroPaginas = numeroPaginas;
        this.ubicacion = ubicacion;
        this.ejemplaresDisponibles = Math.max(ejemplaresDisponibles, 0);
        this.disponible = this.ejemplaresDisponibles > 0;
        this.autor = autor;
        this.editorial = editorial;
        this.categoria = categoria;
    }

    // Descuenta un ejemplar; el libro queda no disponible cuando se acaban.
    public boolean prestar() {
        if (ejemplaresDisponibles > 0) {
            ejemplaresDisponibles--;
            disponible = ejemplaresDisponibles > 0;
            return true;
        }
        return false;
    }

    // Regresa un ejemplar al acervo.
    public void devolver() {
        ejemplaresDisponibles++;
        disponible = true;
    }

    public boolean isDisponible() { return disponible; }
    public String getIsbn() { return isbn; }
    public String getTitulo() { return titulo; }
    public int getAnioPublicacion() { return anioPublicacion; }
    public int getNumeroPaginas() { return numeroPaginas; }
    public String getUbicacion() { return ubicacion; }
    public int getEjemplaresDisponibles() { return ejemplaresDisponibles; }
    public Autor getAutor() { return autor; }
    public Editorial getEditorial() { return editorial; }
    public Categoria getCategoria() { return categoria; }

    @Override
    public String toString() {
        return titulo + " - " + (autor != null ? autor.getNombre() : "Autor desconocido")
                + " (ISBN: " + isbn + ", disponibles: " + ejemplaresDisponibles + ")";
    }
}

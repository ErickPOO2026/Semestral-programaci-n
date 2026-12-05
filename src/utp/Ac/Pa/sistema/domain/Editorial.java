package utp.Ac.Pa.sistema.domain;

public class Editorial {
    private final String idEditorial;
    private final String nombre;
    private final String pais;
    private final String sitioWeb;

    public Editorial(String idEditorial, String nombre, String pais, String sitioWeb) {
        this.idEditorial = idEditorial;
        this.nombre = nombre;
        this.pais = pais;
        this.sitioWeb = sitioWeb;
    }

    public String getIdEditorial() { return idEditorial; }
    public String getNombre() { return nombre; }
    public String getPais() { return pais; }
    public String getSitioWeb() { return sitioWeb; }

    @Override
    public String toString() {
        return nombre + " (" + pais + ")";
    }
}

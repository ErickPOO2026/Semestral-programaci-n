package utp.Ac.Pa.sistema.domain;

public class Editorial {
    private String idEditorial;
    private String nombre;
    private String pais;
    private String sitioWeb;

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
}

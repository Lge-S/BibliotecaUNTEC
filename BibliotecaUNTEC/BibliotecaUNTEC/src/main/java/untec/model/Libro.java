package untec.model;

/**
 * Entidad que representa un libro del catálogo de la Biblioteca Digital UNTEC.
 *
 * @author UNTEC
 * @version 1.0
 */
public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private String isbn;
    private String categoria;
    private int anioPublicacion;
    private boolean disponible;

    public Libro() {}

    public Libro(int id, String titulo, String autor, String isbn,
                 String categoria, int anioPublicacion, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.categoria = categoria;
        this.anioPublicacion = anioPublicacion;
        this.disponible = disponible;
    }

    // ── Getters y Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return "Libro{id=" + id + ", titulo='" + titulo + "', autor='" + autor + "'}";
    }
}

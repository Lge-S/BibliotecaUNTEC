package untec.model;

/**
 * Entidad que representa a un usuario registrado en la Biblioteca Digital UNTEC.
 *
 * @author UNTEC
 * @version 1.0
 */
public class Usuario {

    /** Roles disponibles en el sistema. */
    public enum Rol {
        ADMIN, ESTUDIANTE
    }

    private int id;
    private String nombre;
    private String email;
    private String password;   // almacenado como hash en producción
    private Rol rol;

    public Usuario() {}

    public Usuario(int id, String nombre, String email, String password, Rol rol) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.rol = rol;
    }

    // ── Getters y Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isAdmin() { return Rol.ADMIN.equals(this.rol); }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nombre='" + nombre + "', rol=" + rol + "}";
    }
}

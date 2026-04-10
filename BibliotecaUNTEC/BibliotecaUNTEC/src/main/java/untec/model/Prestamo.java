package untec.model;

import java.time.LocalDate;

/**
 * Entidad que representa un préstamo de un libro a un usuario.
 *
 * @author UNTEC
 * @version 1.0
 */
public class Prestamo {

    public enum Estado {
        ACTIVO, DEVUELTO, VENCIDO
    }

    private int id;
    private int libroId;
    private int usuarioId;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private LocalDate fechaDevuelta;   // null si aún no se devolvió
    private Estado estado;

    // Datos adicionales para vistas (resultado de JOINs)
    private String tituloLibro;
    private String nombreUsuario;

    public Prestamo() {}

    public Prestamo(int id, int libroId, int usuarioId,
                    LocalDate fechaPrestamo, LocalDate fechaDevolucion, Estado estado) {
        this.id = id;
        this.libroId = libroId;
        this.usuarioId = usuarioId;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
        this.estado = estado;
    }

    // ── Getters y Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLibroId() { return libroId; }
    public void setLibroId(int libroId) { this.libroId = libroId; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public void setFechaPrestamo(LocalDate fechaPrestamo) { this.fechaPrestamo = fechaPrestamo; }

    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDate fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }

    public LocalDate getFechaDevuelta() { return fechaDevuelta; }
    public void setFechaDevuelta(LocalDate fechaDevuelta) { this.fechaDevuelta = fechaDevuelta; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public String getTituloLibro() { return tituloLibro; }
    public void setTituloLibro(String tituloLibro) { this.tituloLibro = tituloLibro; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
}

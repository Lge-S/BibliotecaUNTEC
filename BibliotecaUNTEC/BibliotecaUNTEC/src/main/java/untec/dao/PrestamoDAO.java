package untec.dao;

import untec.model.Prestamo;
import untec.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operaciones CRUD sobre la entidad {@link Prestamo}.
 *
 * @author UNTEC
 * @version 1.0
 */
public class PrestamoDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConexion();
    }

    // ── Listar ────────────────────────────────────────────────────────────

    /**
     * Lista todos los préstamos con datos de libro y usuario (JOIN).
     *
     * @return lista completa de préstamos
     */
    public List<Prestamo> listarTodos() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, l.titulo AS titulo_libro, u.nombre AS nombre_usuario
            FROM prestamos p
            JOIN libros   l ON p.libro_id   = l.id
            JOIN usuarios u ON p.usuario_id = u.id
            ORDER BY p.fecha_prestamo DESC
        """;
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs, true));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar préstamos: " + e.getMessage(), e);
        }
        return lista;
    }

    /**
     * Lista los préstamos activos de un usuario específico.
     *
     * @param usuarioId ID del usuario
     * @return préstamos activos del usuario
     */
    public List<Prestamo> listarActivosPorUsuario(int usuarioId) {
        List<Prestamo> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, l.titulo AS titulo_libro, u.nombre AS nombre_usuario
            FROM prestamos p
            JOIN libros   l ON p.libro_id   = l.id
            JOIN usuarios u ON p.usuario_id = u.id
            WHERE p.usuario_id = ? AND p.estado = 'ACTIVO'
            ORDER BY p.fecha_devolucion
        """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs, true));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar préstamos activos: " + e.getMessage(), e);
        }
        return lista;
    }

    // ── Crear préstamo ────────────────────────────────────────────────────

    /**
     * Registra un nuevo préstamo y marca el libro como no disponible.
     * Ambas operaciones se ejecutan en una transacción.
     *
     * @param prestamo datos del préstamo a crear
     * @throws RuntimeException si el libro no está disponible o hay error de BD
     */
    public void crear(Prestamo prestamo) {
        Connection conn = getConn();
        try {
            conn.setAutoCommit(false);

            // 1. Verificar disponibilidad
            String sqlCheck = "SELECT disponible FROM libros WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                ps.setInt(1, prestamo.getLibroId());
                ResultSet rs = ps.executeQuery();
                if (rs.next() && !rs.getBoolean("disponible")) {
                    conn.rollback();
                    throw new IllegalStateException("El libro no está disponible para préstamo.");
                }
            }

            // 2. Insertar préstamo
            String sqlInsert = """
                INSERT INTO prestamos (libro_id, usuario_id, fecha_prestamo, fecha_devolucion, estado)
                VALUES (?, ?, ?, ?, 'ACTIVO')
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setInt(1, prestamo.getLibroId());
                ps.setInt(2, prestamo.getUsuarioId());
                ps.setDate(3, Date.valueOf(prestamo.getFechaPrestamo()));
                ps.setDate(4, Date.valueOf(prestamo.getFechaDevolucion()));
                ps.executeUpdate();
            }

            // 3. Marcar libro como no disponible
            String sqlUpdate = "UPDATE libros SET disponible = FALSE WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setInt(1, prestamo.getLibroId());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { /* ignorar */ }
            throw new RuntimeException("Error al crear préstamo: " + e.getMessage(), e);
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignorar */ }
        }
    }

    // ── Devolver ──────────────────────────────────────────────────────────

    /**
     * Registra la devolución de un préstamo y vuelve a marcar el libro disponible.
     *
     * @param prestamoId ID del préstamo a devolver
     */
    public void devolver(int prestamoId) {
        Connection conn = getConn();
        try {
            conn.setAutoCommit(false);

            // 1. Obtener libro_id del préstamo
            int libroId = -1;
            String sqlGet = "SELECT libro_id FROM prestamos WHERE id = ? AND estado = 'ACTIVO'";
            try (PreparedStatement ps = conn.prepareStatement(sqlGet)) {
                ps.setInt(1, prestamoId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    libroId = rs.getInt("libro_id");
                } else {
                    throw new IllegalStateException("Préstamo no encontrado o ya devuelto.");
                }
            }

            // 2. Actualizar préstamo
            String sqlUpdate = """
                UPDATE prestamos SET estado = 'DEVUELTO', fecha_devuelta = ? WHERE id = ?
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setDate(1, Date.valueOf(LocalDate.now()));
                ps.setInt(2, prestamoId);
                ps.executeUpdate();
            }

            // 3. Marcar libro disponible
            String sqlLibro = "UPDATE libros SET disponible = TRUE WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlLibro)) {
                ps.setInt(1, libroId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { /* ignorar */ }
            throw new RuntimeException("Error al devolver préstamo: " + e.getMessage(), e);
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignorar */ }
        }
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    private Prestamo mapear(ResultSet rs, boolean conJoin) throws SQLException {
        Prestamo p = new Prestamo();
        p.setId(rs.getInt("id"));
        p.setLibroId(rs.getInt("libro_id"));
        p.setUsuarioId(rs.getInt("usuario_id"));
        p.setFechaPrestamo(rs.getDate("fecha_prestamo").toLocalDate());
        p.setFechaDevolucion(rs.getDate("fecha_devolucion").toLocalDate());
        Date devuelta = rs.getDate("fecha_devuelta");
        if (devuelta != null) p.setFechaDevuelta(devuelta.toLocalDate());
        p.setEstado(Prestamo.Estado.valueOf(rs.getString("estado")));
        if (conJoin) {
            p.setTituloLibro(rs.getString("titulo_libro"));
            p.setNombreUsuario(rs.getString("nombre_usuario"));
        }
        return p;
    }
}

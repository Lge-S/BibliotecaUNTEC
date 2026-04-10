package untec.dao;

import untec.model.Libro;
import untec.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operaciones CRUD sobre la entidad {@link Libro}.
 *
 * @author UNTEC
 * @version 1.0
 */
public class LibroDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConexion();
    }

    // ── Listar ────────────────────────────────────────────────────────────

    /**
     * Retorna todos los libros del catálogo.
     *
     * @return lista de todos los libros
     */
    public List<Libro> listarTodos() {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros ORDER BY titulo";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar libros: " + e.getMessage(), e);
        }
        return lista;
    }

    /**
     * Retorna solo los libros disponibles para préstamo.
     *
     * @return lista de libros disponibles
     */
    public List<Libro> listarDisponibles() {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros WHERE disponible = TRUE ORDER BY titulo";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar libros disponibles: " + e.getMessage(), e);
        }
        return lista;
    }

    // ── Buscar ────────────────────────────────────────────────────────────

    /**
     * Busca un libro por su ID.
     *
     * @param id identificador del libro
     * @return libro encontrado o {@code null}
     */
    public Libro buscarPorId(int id) {
        String sql = "SELECT * FROM libros WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar libro: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Busca libros cuyo título o autor contengan el texto dado.
     *
     * @param texto texto a buscar
     * @return lista de libros coincidentes
     */
    public List<Libro> buscarPorTexto(String texto) {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT * FROM libros WHERE LOWER(titulo) LIKE ? OR LOWER(autor) LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String patron = "%" + texto.toLowerCase() + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar libro por texto: " + e.getMessage(), e);
        }
        return lista;
    }

    // ── Insertar ──────────────────────────────────────────────────────────

    /**
     * Inserta un nuevo libro en la base de datos.
     *
     * @param libro libro a insertar
     */
    public void insertar(Libro libro) {
        String sql = """
            INSERT INTO libros (titulo, autor, isbn, categoria, anio_publicacion, disponible)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getIsbn());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getAnioPublicacion());
            ps.setBoolean(6, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar libro: " + e.getMessage(), e);
        }
    }

    // ── Actualizar ────────────────────────────────────────────────────────

    /**
     * Actualiza los datos de un libro existente.
     *
     * @param libro libro con datos actualizados
     */
    public void actualizar(Libro libro) {
        String sql = """
            UPDATE libros SET titulo=?, autor=?, isbn=?, categoria=?,
            anio_publicacion=?, disponible=? WHERE id=?
        """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, libro.getTitulo());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getIsbn());
            ps.setString(4, libro.getCategoria());
            ps.setInt(5, libro.getAnioPublicacion());
            ps.setBoolean(6, libro.isDisponible());
            ps.setInt(7, libro.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar libro: " + e.getMessage(), e);
        }
    }

    // ── Eliminar ──────────────────────────────────────────────────────────

    /**
     * Elimina un libro por su ID.
     *
     * @param id identificador del libro a eliminar
     */
    public void eliminar(int id) {
        String sql = "DELETE FROM libros WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar libro: " + e.getMessage(), e);
        }
    }

    /**
     * Actualiza la disponibilidad de un libro.
     *
     * @param id          ID del libro
     * @param disponible  nuevo estado de disponibilidad
     */
    public void actualizarDisponibilidad(int id, boolean disponible) {
        String sql = "UPDATE libros SET disponible = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setBoolean(1, disponible);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar disponibilidad: " + e.getMessage(), e);
        }
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    private Libro mapear(ResultSet rs) throws SQLException {
        Libro l = new Libro();
        l.setId(rs.getInt("id"));
        l.setTitulo(rs.getString("titulo"));
        l.setAutor(rs.getString("autor"));
        l.setIsbn(rs.getString("isbn"));
        l.setCategoria(rs.getString("categoria"));
        l.setAnioPublicacion(rs.getInt("anio_publicacion"));
        l.setDisponible(rs.getBoolean("disponible"));
        return l;
    }
}

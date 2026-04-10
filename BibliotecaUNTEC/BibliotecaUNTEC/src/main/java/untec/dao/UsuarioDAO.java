package untec.dao;

import untec.model.Usuario;
import untec.util.DatabaseConnection;

import java.sql.*;

/**
 * DAO para operaciones CRUD sobre la entidad {@link Usuario}.
 *
 * @author UNTEC
 * @version 1.0
 */
public class UsuarioDAO {

    private Connection getConn() {
        return DatabaseConnection.getInstance().getConexion();
    }

    /**
     * Busca un usuario por email y contraseña (login).
     *
     * @param email    email del usuario
     * @param password contraseña en texto plano (en producción usar hash)
     * @return {@link Usuario} si las credenciales son válidas, {@code null} si no
     */
    public Usuario autenticar(String email, String password) {
        String sql = "SELECT * FROM usuarios WHERE email = ? AND password = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al autenticar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param id identificador del usuario
     * @return usuario encontrado o {@code null}
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRol(Usuario.Rol.valueOf(rs.getString("rol")));
        return u;
    }
}

package untec.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import untec.dao.UsuarioDAO;
import untec.model.Usuario;

import java.io.IOException;

/**
 * Servlet controlador para el flujo de autenticación (login / logout).
 *
 * <ul>
 *   <li>GET  → muestra el formulario de login (redirige a index.jsp)</li>
 *   <li>POST → procesa las credenciales y gestiona la sesión</li>
 * </ul>
 *
 * @author UNTEC
 * @version 1.0
 */
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * GET: redirige a la página de login.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }

    /**
     * POST: valida credenciales y gestiona la sesión HTTP.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            req.setAttribute("error", "Por favor completa todos los campos.");
            req.getRequestDispatcher("/index.jsp").forward(req, resp);
            return;
        }

        Usuario usuario = usuarioDAO.autenticar(email.trim(), password);

        if (usuario != null) {
            // Crear sesión y guardar usuario
            HttpSession session = req.getSession(true);
            session.setAttribute("usuarioLogueado", usuario);
            session.setMaxInactiveInterval(30 * 60); // 30 minutos
            resp.sendRedirect(req.getContextPath() + "/libros");
        } else {
            req.setAttribute("error", "Correo o contraseña incorrectos.");
            req.getRequestDispatcher("/index.jsp").forward(req, resp);
        }
    }
}

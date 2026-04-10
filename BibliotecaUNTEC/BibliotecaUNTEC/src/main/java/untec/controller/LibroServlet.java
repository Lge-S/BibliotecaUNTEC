package untec.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import untec.dao.LibroDAO;
import untec.model.Libro;
import untec.model.Usuario;

import java.io.IOException;
import java.util.List;

/**
 * Servlet controlador para la gestión del catálogo de libros.
 *
 * <p>Parámetro {@code accion} determina la operación:</p>
 * <ul>
 *   <li>GET  (sin acción) → lista todos los libros</li>
 *   <li>GET  accion=buscar → búsqueda por texto</li>
 *   <li>POST accion=agregar   → inserta nuevo libro (solo ADMIN)</li>
 *   <li>POST accion=eliminar  → elimina libro por ID (solo ADMIN)</li>
 * </ul>
 *
 * @author UNTEC
 * @version 1.0
 */
public class LibroServlet extends HttpServlet {

    private final LibroDAO libroDAO = new LibroDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        List<Libro> libros;

        if ("buscar".equals(accion)) {
            String texto = req.getParameter("q");
            libros = (texto != null && !texto.isBlank())
                    ? libroDAO.buscarPorTexto(texto.trim())
                    : libroDAO.listarTodos();
            req.setAttribute("busqueda", texto);
        } else {
            libros = libroDAO.listarTodos();
        }

        req.setAttribute("libros", libros);
        req.getRequestDispatcher("/WEB-INF/views/libros/lista.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogueado") : null;

        if (usuario == null || !usuario.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Acción no permitida.");
            return;
        }

        String accion = req.getParameter("accion");

        switch (accion != null ? accion : "") {
            case "agregar" -> {
                Libro libro = new Libro();
                libro.setTitulo(req.getParameter("titulo"));
                libro.setAutor(req.getParameter("autor"));
                libro.setIsbn(req.getParameter("isbn"));
                libro.setCategoria(req.getParameter("categoria"));
                libro.setAnioPublicacion(parseInt(req.getParameter("anio"), 2000));
                libroDAO.insertar(libro);
                session.setAttribute("mensaje", "Libro agregado correctamente.");
            }
            case "eliminar" -> {
                int id = parseInt(req.getParameter("id"), -1);
                if (id > 0) libroDAO.eliminar(id);
                session.setAttribute("mensaje", "Libro eliminado.");
            }
            default -> session.setAttribute("error", "Acción desconocida.");
        }

        resp.sendRedirect(req.getContextPath() + "/libros");
    }

    private int parseInt(String valor, int defecto) {
        try { return Integer.parseInt(valor); }
        catch (NumberFormatException e) { return defecto; }
    }
}

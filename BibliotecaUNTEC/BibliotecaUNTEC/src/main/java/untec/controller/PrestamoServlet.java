package untec.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import untec.dao.PrestamoDAO;
import untec.model.Prestamo;
import untec.model.Usuario;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servlet controlador para la gestión de préstamos y devoluciones.
 *
 * <ul>
 *   <li>GET  → lista préstamos (todos si ADMIN, propios si ESTUDIANTE)</li>
 *   <li>POST accion=prestar   → crea un nuevo préstamo</li>
 *   <li>POST accion=devolver  → registra la devolución</li>
 * </ul>
 *
 * @author UNTEC
 * @version 1.0
 */
public class PrestamoServlet extends HttpServlet {

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        List<Prestamo> prestamos;
        if (usuario.isAdmin()) {
            prestamos = prestamoDAO.listarTodos();
        } else {
            prestamos = prestamoDAO.listarActivosPorUsuario(usuario.getId());
        }

        req.setAttribute("prestamos", prestamos);
        req.getRequestDispatcher("/WEB-INF/views/prestamos/lista.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        String accion = req.getParameter("accion");

        try {
            switch (accion != null ? accion : "") {
                case "prestar" -> {
                    int libroId = Integer.parseInt(req.getParameter("libroId"));
                    Prestamo p = new Prestamo();
                    p.setLibroId(libroId);
                    p.setUsuarioId(usuario.getId());
                    p.setFechaPrestamo(LocalDate.now());
                    p.setFechaDevolucion(LocalDate.now().plusDays(14)); // 14 días de préstamo
                    prestamoDAO.crear(p);
                    session.setAttribute("mensaje", "Préstamo registrado. Fecha devolución: "
                            + p.getFechaDevolucion());
                }
                case "devolver" -> {
                    int prestamoId = Integer.parseInt(req.getParameter("prestamoId"));
                    prestamoDAO.devolver(prestamoId);
                    session.setAttribute("mensaje", "Devolución registrada correctamente.");
                }
                default -> session.setAttribute("error", "Acción no reconocida.");
            }
        } catch (IllegalStateException e) {
            session.setAttribute("error", e.getMessage());
        } catch (Exception e) {
            session.setAttribute("error", "Error inesperado: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/prestamos");
    }
}

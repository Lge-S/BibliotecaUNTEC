package untec.util;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * Filtro de autenticación que protege las rutas privadas de la aplicación.
 * Redirige al login si no hay sesión activa.
 *
 * @author UNTEC
 * @version 1.0
 */
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        boolean logueado = (session != null && session.getAttribute("usuarioLogueado") != null);

        if (logueado) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
        }
    }
}

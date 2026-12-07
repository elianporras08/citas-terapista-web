package pe.edu.senati.citas_terapista_web.filtro;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_terapista_web.comun.Html;
import pe.edu.senati.citas_terapista_web.comun.Json;
import pe.edu.senati.citas_terapista_web.comun.Sesion;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioSesion;

/**
 * Filtro: sin sesión corta la petición con 401 (API) o redirige al login (páginas);
 * con un rol que no corresponde responde 403.
 */
@WebFilter("/*")
public class AuthFiltro implements Filter {

    /** Roles que pueden usar este módulo. */
    private static final Set<String> ROLES = Set.of("TERAPISTA");

    private final Json json;

    public AuthFiltro(Json json) {
        this.json = json;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (esPublica(req)) {
            chain.doFilter(request, response);
            return;
        }
        String ruta = req.getRequestURI();
        boolean api = ruta.startsWith("/api/");
        boolean servletWeb = ruta.startsWith("/web/");
        HttpSession sesion = req.getSession(false);
        if (sesion == null || sesion.getAttribute(Sesion.USUARIO) == null) {
            if (api) {
                json.error(resp, 401, "Primero inicia sesión en POST /api/auth/login");
            } else {
                resp.sendRedirect(servletWeb ? "/web/login" : "/login");
            }
            return;
        }
        UsuarioSesion usuario = (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);
        if (!ROLES.contains(usuario.rol())) {
            if (api) {
                json.error(resp, 403, "Tu rol (" + usuario.rol() + ") no puede usar esta API");
            } else {
                resp.setStatus(403);
                Html.enviar(req, resp, "Acceso denegado",
                        Html.error("Tu rol (" + usuario.rol() + ") no puede usar este módulo"));
            }
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean esPublica(HttpServletRequest req) {
        String ruta = req.getRequestURI();
        String metodo = req.getMethod();
        return ruta.equals("/login")
                || ruta.equals("/logout")
                || ruta.equals("/web/login")
                || ruta.equals("/api/auth/login")
                || ruta.equals("/error")
                || ruta.equals("/favicon.ico")
                || ruta.startsWith("/css/")
                || ruta.startsWith("/h2-console")
                || (metodo.equals("GET") && ruta.startsWith("/api/horarios"))
                || (metodo.equals("GET") && (ruta.equals("/api/estado") || ruta.equals("/api/info")));
    }
}

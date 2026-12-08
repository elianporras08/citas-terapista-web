package pe.edu.senati.citas_terapista_web.web;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_terapista_web.comun.Html;
import pe.edu.senati.citas_terapista_web.comun.Sesion;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioSesion;

@WebServlet("/web/inicio")
public class InicioWebServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        UsuarioSesion usuario = (sesion != null) ? (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO) : null;

        Object inicio = getServletContext().getAttribute("inicio");
        AtomicInteger activas = (AtomicInteger) getServletContext().getAttribute("sesionesActivas");

        StringBuilder html = new StringBuilder();

        if (usuario == null) {
            html.append("<p>Aún no has iniciado sesión. <a href='/web/login'>Iniciar sesión</a></p>");
        } else {
            html.append("<p>Bienvenido, <strong>")
                    .append(Html.esc(usuario.email()))
                    .append("</strong> (Rol: ")
                    .append(Html.esc(usuario.rol()))
                    .append(")</p>");
        }

        html.append("<h2>Páginas del sistema</h2>");
        html.append("<div style='display:flex;gap:10px;flex-wrap:wrap;margin-bottom:16px'>");
        html.append("<a class='boton' href='/web/horarios'>Horarios</a>");
        html.append("<a class='boton' href='/web/terapistas'>Terapistas</a>");
        html.append("<a class='boton' href='/web/clientes'>Clientes</a>");
        html.append("<a class='boton' href='/web/citas'>Citas</a>");
        html.append("</div>");

        html.append("<h2>Estado de la aplicación</h2>");
        html.append("<table>");
        html.append("<tbody>");
        html.append("<tr><th>Hora de inicio</th><td>")
                .append(inicio == null ? "" : Html.esc(inicio))
                .append("</td></tr>");
        html.append("<tr><th>Sesiones activas</th><td>")
                .append(activas == null ? "0" : Html.esc(activas.get()))
                .append("</td></tr>");
        html.append("</tbody>");
        html.append("</table>");

        Html.enviar(req, resp, "Módulo Terapista", html.toString());
    }
}

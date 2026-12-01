package pe.edu.senati.citas_terapista_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_terapista_web.comun.Html;
import pe.edu.senati.citas_terapista_web.dao.HorarioDao;
import pe.edu.senati.citas_terapista_web.modelo.Horario;

/**
 * Páginas de horarios escritas con out.println (sin Thymeleaf):
 * GET /web/horarios       lista
 * GET /web/horarios?id=5  detalle (botón: DELETE /api/horarios/5 con fetch)
 */
@WebServlet("/web/horarios")
public class HorarioWebServlet extends HttpServlet {

    private final HorarioDao dao;

    public HorarioWebServlet(HorarioDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = Html.id(req);
            if (id == null) {
                lista(req, resp);
            } else {
                detalle(req, resp, id);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Horarios", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long filtro = Html.param(req, "terapistaId") == null ? null : Long.valueOf(Html.param(req, "terapistaId"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label>Terapista (id)</label><input type=\"number\" name=\"terapistaId\" value=\"" + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/horarios\">Quitar filtro</a></form>");
        html.append("<table><tr><th>Id</th><th>Terapista</th><th>Día (1 = lunes ... 7 = domingo)</th><th>Hora de inicio</th><th>Hora de fin</th><th>Acción</th></tr>");
        for (Horario horario : dao.listar(filtro)) {
            html.append("<tr><td>" + horario.getId() + "</td>"
                    + "<td>" + Html.esc(horario.getTerapistaId()) + "</td>"
                    + "<td>" + Html.esc(horario.getDiaSemana()) + "</td>"
                    + "<td>" + Html.esc(horario.getHoraInicio()) + "</td>"
                    + "<td>" + Html.esc(horario.getHoraFin()) + "</td>"
                    + "<td><a href=\"/web/horarios?id=" + horario.getId() + "\">Ver</a></td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Horarios", html.toString());
    }

    private void detalle(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
        Horario horario = dao.buscar(id).orElse(null);
        if (horario == null) {
            resp.setStatus(404);
            Html.enviar(req, resp, "No encontrado", Html.error("No existe el horario " + id));
            return;
        }
        StringBuilder html = new StringBuilder("<table>"
                + "<tr><th>Id</th><td>" + horario.getId() + "</td></tr>"
                + "<tr><th>Terapista</th><td>" + Html.esc(horario.getTerapistaId()) + "</td></tr>"
                + "<tr><th>Día (1 = lunes ... 7 = domingo)</th><td>" + Html.esc(horario.getDiaSemana()) + "</td></tr>"
                + "<tr><th>Hora de inicio</th><td>" + Html.esc(horario.getHoraInicio()) + "</td></tr>"
                + "<tr><th>Hora de fin</th><td>" + Html.esc(horario.getHoraFin()) + "</td></tr>"
                + "</table>");
        // DELETE con fetch: un formulario no puede enviar DELETE
        html.append("<button class=\"peligro\" onclick=\"if (confirm('¿Borrar este registro?')) "
                + "api('DELETE', '/api/horarios/" + id + "', null, '/web/horarios?ok')\">Borrar</button>");
        html.append(" <a class=\"boton\" href=\"/web/horarios\">Volver</a>");
        Html.enviar(req, resp, "Día " + horario.getDiaSemana(), html.toString());
    }
}
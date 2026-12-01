package pe.edu.senati.citas_terapista_web.web;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_terapista_web.comun.Html;
import pe.edu.senati.citas_terapista_web.dao.CitaDao;
import pe.edu.senati.citas_terapista_web.modelo.Cita;

@WebServlet("/web/citas")
public class CitaWebServlet extends HttpServlet {

    private final CitaDao dao;

    public CitaWebServlet(CitaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            lista(req, resp);
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Citas", Html.error("Formato de fecha inválido. Usa AAAA-MM-DD."));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String paramFecha = Html.param(req, "fecha");
        LocalDate filtro = (paramFecha == null) ? LocalDate.now() : LocalDate.parse(paramFecha);
        List<Cita> citas = dao.listar(filtro);

        StringBuilder html = new StringBuilder();
        html.append("<h1>Citas</h1>");
        html.append("<form method='get' action='/web/citas'>");
        html.append("<label>Día</label> ");
        html.append("<input type='date' name='fecha' value='").append(Html.esc(filtro.toString())).append("'> ");
        html.append("<button type='submit'>Ver ese día</button>");
        html.append("</form>");

        html.append("<table>");
        html.append("<thead><tr>")
                .append("<th>Id</th>")
                .append("<th>Cliente</th>")
                .append("<th>Terapista</th>")
                .append("<th>Servicio</th>")
                .append("<th>Fecha y hora</th>")
                .append("<th>Estado</th>")
                .append("<th>Valoración</th>")
                .append("<th>Acción</th>")
                .append("</tr></thead>");
        html.append("<tbody>");

        for (Cita cita : citas) {
            html.append("<tr>");
            html.append("<td>").append(Html.esc(String.valueOf(cita.getId()))).append("</td>");
            html.append("<td>").append(Html.esc(String.valueOf(cita.getClienteId()))).append("</td>");
            html.append("<td>").append(Html.esc(String.valueOf(cita.getTerapistaId()))).append("</td>");
            html.append("<td>").append(Html.esc(String.valueOf(cita.getServicioId()))).append("</td>");
            html.append("<td>").append(Html.esc(String.valueOf(cita.getHoraProgramada()))).append("</td>");
            html.append("<td>").append(Html.esc(cita.getEstado())).append("</td>");
            html.append("<td>").append(cita.getValoracion() == null ? "" : Html.esc(String.valueOf(cita.getValoracion()))).append("</td>");
            if ("RESERVADA".equals(cita.getEstado())) {
                html.append("<td><button type='button' onclick=\"api('PUT', '/api/citas/")
                        .append(cita.getId())
                        .append("/atender', null, location.href)\">Atender</button></td>");
            } else {
                html.append("<td></td>");
            }
            html.append("</tr>");
        }

        html.append("</tbody></table>");
        Html.enviar(req, resp, "Citas", html.toString());
    }
}

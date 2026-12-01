package pe.edu.senati.citas_terapista_web.servlet;

import org.springframework.dao.DataIntegrityViolationException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_terapista_web.comun.Json;
import pe.edu.senati.citas_terapista_web.dao.HorarioDao;
import pe.edu.senati.citas_terapista_web.modelo.Horario;

/**
 * Servlet de horarios:
 * GET    /api/horarios?terapistaId=...
 * GET    /api/horarios/{id}
 * POST   /api/horarios
 * PUT    /api/horarios/{id}
 * DELETE /api/horarios/{id}
 */
@WebServlet("/api/horarios/*")
public class HorarioServlet extends HttpServlet {

    private final HorarioDao dao;
    private final Json json;

    public HorarioServlet(HorarioDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                Long filtro = req.getParameter("terapistaId") == null ? null : Long.valueOf(req.getParameter("terapistaId"));
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                    horario -> json.enviar(resp, 200, horario),
                    () -> json.error(resp, 404, "No existe el horario " + id));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Horario horario = json.leer(req, Horario.class);
            validar(horario);
            json.enviar(resp, 201, dao.crear(horario));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "Ese terapista ya tiene un horario ese día y a esa hora");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.error(resp, 400, "Falta el id en la ruta: /api/horarios/{id}");
                return;
            }
            Horario horario = json.leer(req, Horario.class);
            validar(horario);
            if (!dao.actualizar(id, horario)) {
                json.error(resp, 404, "No existe el horario " + id);
                return;
            }
            json.enviar(resp, 200, dao.buscar(id).orElseThrow());
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "Ese terapista ya tiene un horario ese día y a esa hora");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null || !dao.borrar(id)) {
                json.error(resp, 404, "No existe el horario " + id);
                return;
            }
            resp.setStatus(204); // 204: hecho, sin contenido
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "No se puede borrar: otros registros lo usan");
        }
    }

    /** Con Servlets las validaciones se escriben a mano. */
    private void validar(Horario horario) {
        if (horario.getTerapistaId() == null) {
            throw new IllegalArgumentException("Falta el campo Terapista");
        }
        if (horario.getDiaSemana() == null) {
            throw new IllegalArgumentException("Falta el campo Día (1 = lunes ... 7 = domingo)");
        }
        if (horario.getDiaSemana() != null && (horario.getDiaSemana() < 1 || horario.getDiaSemana() > 7)) {
            throw new IllegalArgumentException("Día (1 = lunes ... 7 = domingo): debe estar entre 1 y 7");
        }
        if (horario.getHoraInicio() == null) {
            throw new IllegalArgumentException("Falta el campo Hora de inicio");
        }
        if (horario.getHoraFin() == null) {
            throw new IllegalArgumentException("Falta el campo Hora de fin");
        }
    }
}
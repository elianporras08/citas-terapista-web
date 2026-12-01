package pe.edu.senati.citas_terapista_web.servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.dao.DataIntegrityViolationException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_terapista_web.comun.Json;
import pe.edu.senati.citas_terapista_web.dao.CitaDao;
import pe.edu.senati.citas_terapista_web.modelo.Cita;

@WebServlet("/api/citas/*")
public class CitaServlet extends HttpServlet {

    private final CitaDao dao;
    private final Json json;

    public CitaServlet(CitaDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                String paramFecha = req.getParameter("fecha");
                LocalDate filtro = (paramFecha == null) ? LocalDate.now() : LocalDate.parse(paramFecha);
                json.enviar(resp, 200, dao.listar(filtro));
            } else {
                Cita cita = dao.buscar(id).orElse(null);
                if (cita != null) {
                    json.enviar(resp, 200, cita);
                } else {
                    json.error(resp, 404, "No existe la cita " + id);
                }
            }
        } catch (DateTimeParseException e) {
            json.error(resp, 400, "La fecha debe tener el formato AAAA-MM-DD");
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Cita cita = json.leer(req, Cita.class);
            validar(cita);
            json.enviar(resp, 201, dao.crear(cita));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "El terapista ya tiene una cita a esa hora");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.error(resp, 400, "Falta el id en la ruta: /api/citas/{id}");
                return;
            }
            if ("atender".equals(json.subruta(req))) {
                Cita actual = dao.buscar(id).orElse(null);
                if (actual == null) {
                    json.error(resp, 404, "No existe la cita " + id);
                    return;
                }
                if (!"RESERVADA".equals(actual.getEstado())) {
                    json.error(resp, 409, "Solo se puede atender si está RESERVADA; está " + actual.getEstado());
                    return;
                }
                dao.cambiarEstado(id, "ATENDIDA");
                json.enviar(resp, 200, dao.buscar(id).orElseThrow());
            } else {
                json.error(resp, 404, "Usa PUT /api/citas/{id}/atender");
            }
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    private void validar(Cita cita) {
        if (cita.getClienteId() == null) {
            throw new IllegalArgumentException("Falta el campo Cliente");
        }
        if (cita.getTerapistaId() == null) {
            throw new IllegalArgumentException("Falta el campo Terapista");
        }
        if (cita.getServicioId() == null) {
            throw new IllegalArgumentException("Falta el campo Servicio");
        }
        if (cita.getHoraProgramada() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha y hora");
        }
        if (!cita.getHoraProgramada().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Fecha y hora: debe ser en el futuro");
        }
    }
}

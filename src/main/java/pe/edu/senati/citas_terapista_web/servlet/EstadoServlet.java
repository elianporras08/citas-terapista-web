package pe.edu.senati.citas_terapista_web.servlet;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_terapista_web.comun.Json;

@WebServlet("/api/estado")
public class EstadoServlet extends HttpServlet {

    private final Json json;

    public EstadoServlet(Json json) {
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> estado = new LinkedHashMap<>();
        estado.put("inicio", getServletContext().getAttribute("inicio"));
        estado.put("sesionesActivas", getServletContext().getAttribute("sesionesActivas"));
        json.enviar(resp, 200, estado);
    }
}

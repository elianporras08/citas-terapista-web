package pe.edu.senati.citas_terapista_web.comun;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioSesion;

/**
 * Ayuda para escribir páginas HTML desde un Servlet: cabecera, menú, pie, estilos y un poco de JavaScript.
 * Todo el HTML se arma con texto en Java. En la clase 4, Thymeleaf reemplaza esta clase por plantillas .html
 */
public final class Html {

    /** Enlaces del menú: ruta y texto. */
    private static final String[][] MENU = {
        {"/web/inicio", "Inicio"},
        {"/web/horarios", "Horarios"},
        {"/web/terapistas", "Terapistas"},
        {"/web/clientes", "Clientes"},
        {"/web/citas", "Citas"}
    };

    private static final String ESTILOS = """
        * { box-sizing: border-box; }
        body { font-family: 'Segoe UI', system-ui, Arial, sans-serif; margin: 0; background: #E6E8EC; color: #162447; }
        nav { background: #1D3B94; padding: 12px 24px; display: flex; gap: 18px; align-items: center; border-bottom: 3px solid #4A6FE3; }
        nav a { color: #F4F6FA; text-decoration: none; font-weight: 700; letter-spacing: 0.4px; padding: 4px 8px; border-radius: 4px; transition: background 0.15s; }
        nav a:hover { background: #2D52C4; }
        nav .usuario { margin-left: auto; color: #C7D7FF; font-size: 14px; font-weight: 600; }
        main { max-width: 1020px; margin: 26px auto; background: #F8F9FB; padding: 24px 30px; border: 2px solid #1D3B94; border-radius: 6px; box-shadow: 6px 6px 0 #1D3B94; }
        h1 { margin-top: 0; color: #1D3B94; font-size: 24px; letter-spacing: 0.5px; border-bottom: 2px solid #C7D7FF; padding-bottom: 8px; }
        table { border-collapse: collapse; width: 100%; margin-top: 14px; background: #FFFFFF; border: 1.5px solid #1D3B94; }
        th, td { border: 1px solid #C7D7FF; padding: 9px 10px; text-align: left; }
        th { background: #1D3B94; color: #FFFFFF; font-weight: 700; font-size: 13px; text-transform: uppercase; letter-spacing: 0.5px; }
        tr:nth-child(even) td { background: #F1F4FA; }
        tr:hover td { background: #E3EAFC; }
        label { display: block; margin-top: 12px; margin-bottom: 4px; font-weight: 700; color: #1D3B94; font-size: 14px; }
        input, select { padding: 8px 10px; width: 100%; max-width: 360px; border: 1.5px solid #4A6FE3; border-radius: 4px; background: #FFFFFF; color: #162447; }
        input:focus, select:focus { outline: none; border-color: #1D3B94; box-shadow: 0 0 0 3px rgba(74, 111, 227, 0.22); }
        input[type=checkbox] { width: auto; accent-color: #1D3B94; }
        button, .boton { background: #2D52C4; color: #FFFFFF; border: 1.5px solid #1D3B94; padding: 8px 16px; border-radius: 4px; font-weight: 700; cursor: pointer; text-decoration: none; display: inline-block; margin-top: 12px; box-shadow: 2px 2px 0 #1D3B94; }
        button:hover, .boton:hover { background: #1D3B94; }
        .peligro { background: #DC2626; border-color: #7F1D1D; box-shadow: 2px 2px 0 #7F1D1D; }
        .peligro:hover { background: #B91C1C; }
        .ok { background: #DCFCE7; color: #166534; padding: 10px 12px; border: 1.5px solid #166534; border-radius: 4px; font-weight: 600; }
        .error { background: #FEE2E2; color: #991B1B; padding: 10px 12px; border: 1.5px solid #991B1B; border-radius: 4px; font-weight: 600; }
        footer { text-align: center; color: #4B5563; font-size: 13px; margin: 22px; }
        """;

    /** fetch() para llamar a la API con PUT o DELETE (un formulario HTML solo sabe hacer GET y POST). */
    private static final String SCRIPT = """
        async function api(metodo, url, datos, volverA) {
            const opciones = { method: metodo, headers: {} };
            if (datos) {
                opciones.headers["Content-Type"] = "application/json";
                opciones.body = JSON.stringify(datos);
            }
            const r = await fetch(url, opciones);   // la cookie JSESSIONID va sola
            if (r.ok) { location.href = volverA; return; }
            let texto = "Error " + r.status;
            try { texto = (await r.json()).message; } catch (e) { }
            const caja = document.getElementById("msg");
            caja.textContent = texto;
            caja.className = "error";
        }
        function datosDe(form) {                    // formulario -> objeto para el JSON
            const datos = Object.fromEntries(new FormData(form));
            for (const k in datos) { if (datos[k] === "") datos[k] = null; }
            form.querySelectorAll("input[type=checkbox]").forEach(c => datos[c.name] = c.checked);
            return datos;
        }
        """;

    private Html() {
    }

    /** Escribe la página completa: cabecera + menú + cuerpo + pie. */
    public static void enviar(HttpServletRequest req, HttpServletResponse resp, String titulo, String cuerpo) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">");
        out.println("<title>" + esc(titulo) + " · citas-terapista-web</title>");
        out.println("<style>" + ESTILOS + "</style></head><body>");
        out.println(menu(req));
        out.println("<main><h1>" + esc(titulo) + "</h1>");
        if (req.getParameter("ok") != null) {
            out.println("<p class=\"ok\">Listo: los cambios se guardaron.</p>");
        }
        out.println("<p id=\"msg\"></p>");
        out.println(cuerpo);
        out.println("</main><footer>citas-terapista-web · página escrita con out.println desde un Servlet</footer>");
        out.println("<script>" + SCRIPT + "</script></body></html>");
    }

    private static String menu(HttpServletRequest req) {
        StringBuilder sb = new StringBuilder("<nav>");
        for (String[] enlace : MENU) {
            sb.append("<a href=\"").append(enlace[0]).append("\">").append(enlace[1]).append("</a>");
        }
        HttpSession sesion = req.getSession(false);
        Object usuario = sesion == null ? null : sesion.getAttribute(Sesion.USUARIO);
        if (usuario instanceof UsuarioSesion u) {
            sb.append("<span class=\"usuario\">").append(esc(u.email())).append(" (").append(esc(u.rol())).append(")</span>");
            sb.append("<a href=\"/web/salir\">Salir</a>");
        } else {
            sb.append("<a class=\"usuario\" href=\"/web/login\">Iniciar sesión</a>");
        }
        return sb.append("</nav>").toString();
    }

    /** Escapa el texto: un nombre como <script>alert(1)</script> se muestra, no se ejecuta. */
    public static String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Parámetro del formulario o de la URL; null si no vino o está vacío. */
    public static String param(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** El ?id=5 de la URL; null si no vino. */
    public static Long id(HttpServletRequest req) {
        String valor = param(req, "id");
        return valor == null ? null : Long.valueOf(valor);
    }

    public static String error(String texto) {
        return "<p class=\"error\">" + esc(texto) + "</p>";
    }
}
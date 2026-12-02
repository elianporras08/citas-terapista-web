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
        :root { --lila: #CFC8F3; --lila-suave: #E4DFFA; --lila-medio: #B4AAE8; --tinta: #121212; --papel: #F7F5FF; }
        * { box-sizing: border-box; }
        body { font-family: 'Segoe UI', system-ui, Arial, sans-serif; margin: 0; color: var(--tinta);
               background-color: var(--lila);
               background-image: linear-gradient(rgba(18,18,18,0.07) 1px, transparent 1px), linear-gradient(90deg, rgba(18,18,18,0.07) 1px, transparent 1px);
               background-size: 28px 28px; }
        nav { background: var(--tinta); padding: 12px 24px; display: flex; gap: 10px; align-items: center; flex-wrap: wrap; border-bottom: 4px solid var(--tinta); }
        nav a { color: var(--lila); text-decoration: none; font-weight: 800; text-transform: uppercase; letter-spacing: 1.5px; font-size: 13px; padding: 6px 12px; border: 2px solid transparent; transition: all 0.15s; }
        nav a:hover { background: var(--lila); color: var(--tinta); border-color: var(--lila); }
        nav .usuario { margin-left: auto; color: var(--lila-suave); font-size: 13px; font-weight: 600; letter-spacing: 0.5px; text-transform: none; }
        main { max-width: 1020px; margin: 32px auto; background: var(--papel); padding: 26px 32px; border: 3px solid var(--tinta); box-shadow: 10px 10px 0 var(--tinta); }
        h1 { margin-top: 0; color: var(--tinta); font-family: 'Arial Black', 'Segoe UI Black', Impact, sans-serif; font-size: 34px; text-transform: uppercase; letter-spacing: 1px; line-height: 1; padding-bottom: 12px; border-bottom: 3px solid var(--tinta); }
        table { border-collapse: collapse; width: 100%; margin-top: 16px; background: #FFFFFF; border: 3px solid var(--tinta); box-shadow: 6px 6px 0 var(--tinta); }
        th, td { border: 1.5px solid var(--tinta); padding: 10px 12px; text-align: left; }
        th { background: var(--tinta); color: var(--lila); font-weight: 800; font-size: 12px; text-transform: uppercase; letter-spacing: 1.2px; }
        tr:nth-child(even) td { background: var(--lila-suave); }
        tr:hover td { background: var(--lila); }
        label { display: block; margin-top: 14px; margin-bottom: 5px; font-weight: 800; color: var(--tinta); font-size: 12px; text-transform: uppercase; letter-spacing: 1px; }
        input, select { padding: 9px 11px; width: 100%; max-width: 360px; border: 2px solid var(--tinta); border-radius: 0; background: #FFFFFF; color: var(--tinta); font-size: 14px; }
        input:focus, select:focus { outline: none; background: var(--lila-suave); box-shadow: 4px 4px 0 var(--tinta); }
        input[type=checkbox] { width: auto; accent-color: var(--tinta); }
        button, .boton { background: var(--tinta); color: var(--lila); border: 2px solid var(--tinta); padding: 9px 18px; border-radius: 0; font-weight: 800; font-size: 13px; text-transform: uppercase; letter-spacing: 1px; cursor: pointer; text-decoration: none; display: inline-block; margin-top: 12px; box-shadow: 4px 4px 0 var(--lila-medio); transition: transform 0.1s, box-shadow 0.1s; }
        button:hover, .boton:hover { background: var(--lila); color: var(--tinta); box-shadow: 4px 4px 0 var(--tinta); }
        button:active, .boton:active { transform: translate(3px, 3px); box-shadow: 1px 1px 0 var(--tinta); }
        .peligro { background: #FFFFFF; color: #B3261E; border-color: #B3261E; box-shadow: 4px 4px 0 #B3261E; }
        .peligro:hover { background: #B3261E; color: #FFFFFF; box-shadow: 4px 4px 0 var(--tinta); }
        .ok { background: #E3F6E8; color: #14532D; padding: 10px 14px; border: 2px solid var(--tinta); box-shadow: 4px 4px 0 var(--tinta); font-weight: 700; }
        .error { background: #FDE2E1; color: #8A1C17; padding: 10px 14px; border: 2px solid var(--tinta); box-shadow: 4px 4px 0 var(--tinta); font-weight: 700; }
        footer { text-align: center; color: var(--tinta); font-size: 12px; font-weight: 700; text-transform: uppercase; letter-spacing: 1.5px; margin: 26px; }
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
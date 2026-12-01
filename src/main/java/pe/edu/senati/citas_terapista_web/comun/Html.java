package pe.edu.senati.citas_terapista_web.comun;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public final class Html {

    private static final String ESTILOS = """
            * { box-sizing: border-box; }
            body {
                margin: 0;
                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                background: #f4f6f9;
                color: #1f2937;
                line-height: 1.5;
            }
            nav {
                background: #1e3a8a;
                color: #ffffff;
                padding: 0.75rem 1.5rem;
                display: flex;
                gap: 1.25rem;
                align-items: center;
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }
            nav a {
                color: #e0e7ff;
                text-decoration: none;
                font-weight: 500;
                padding: 0.35rem 0.6rem;
                border-radius: 4px;
            }
            nav a:hover {
                background: #1d4ed8;
                color: #ffffff;
            }
            main {
                max-width: 1000px;
                margin: 1.5rem auto;
                background: #ffffff;
                padding: 1.5rem 2rem;
                border-radius: 8px;
                box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
            }
            h1, h2 { color: #1e3a8a; margin-top: 0; }
            form {
                display: flex;
                gap: 0.75rem;
                align-items: center;
                margin-bottom: 1.25rem;
                flex-wrap: wrap;
            }
            input, select, button {
                padding: 0.45rem 0.75rem;
                border: 1px solid #cbd5e1;
                border-radius: 4px;
                font-size: 0.95rem;
            }
            button {
                background: #2563eb;
                color: #ffffff;
                border-color: #2563eb;
                cursor: pointer;
                font-weight: 500;
            }
            button:hover { background: #1d4ed8; }
            table {
                width: 100%;
                border-collapse: collapse;
                margin-top: 0.75rem;
            }
            th, td {
                border: 1px solid #e2e8f0;
                padding: 0.6rem 0.75rem;
                text-align: left;
            }
            th {
                background: #eff6ff;
                color: #1e3a8a;
                font-weight: 600;
            }
            tr:nth-child(even) td { background: #f8fafc; }
            .error {
                background: #fee2e2;
                color: #991b1b;
                border: 1px solid #fecaca;
                padding: 0.75rem 1rem;
                border-radius: 4px;
                margin-bottom: 1rem;
            }
            .ok {
                background: #dcfce7;
                color: #166534;
                border: 1px solid #bbf7d0;
                padding: 0.75rem 1rem;
                border-radius: 4px;
                margin-bottom: 1rem;
            }
            footer {
                text-align: center;
                color: #64748b;
                font-size: 0.85rem;
                margin: 2rem 0;
            }
            """;

    private static final String SCRIPT_API = """
            async function api(metodo, url, datos, volverA) {
                try {
                    const opciones = {
                        method: metodo,
                        credentials: 'same-origin',
                        headers: {}
                    };
                    if (datos !== null && datos !== undefined) {
                        opciones.headers['Content-Type'] = 'application/json';
                        opciones.body = JSON.stringify(datos);
                    }
                    const resp = await fetch(url, opciones);
                    if (!resp.ok) {
                        let mensaje = 'Error ' + resp.status;
                        try {
                            const err = await resp.json();
                            if (err && err.error) mensaje = err.error;
                        } catch (e) {}
                        alert(mensaje);
                        return;
                    }
                    window.location.href = volverA || window.location.href;
                } catch (e) {
                    alert('Error de comunicación con el servidor');
                }
            }
            """;

    private Html() {
    }

    public static void enviar(HttpServletRequest req, HttpServletResponse resp, String titulo, String cuerpo)
            throws IOException {
        resp.setContentType("text/html; charset=UTF-8");
        PrintWriter out = resp.getWriter();
        String ok = param(req, "ok");
        String err = param(req, "error");

        out.println("<!DOCTYPE html>");
        out.println("<html lang='es'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>" + esc(titulo) + "</title>");
        out.println("<style>" + ESTILOS + "</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<nav>");
        out.println("<a href='/web/inicio'>Inicio</a>");
        out.println("<a href='/web/horarios'>Horarios</a>");
        out.println("<a href='/web/terapistas'>Terapistas</a>");
        out.println("<a href='/web/clientes'>Clientes</a>");
        out.println("<a href='/web/citas'>Citas</a>");
        out.println("</nav>");
        out.println("<main>");
        if (ok != null) {
            out.println("<div class='ok'>" + esc(ok) + "</div>");
        }
        if (err != null) {
            out.println(error(err));
        }
        out.println(cuerpo);
        out.println("</main>");
        out.println("<footer>Citas Terapista Web &middot; Módulo Terapista</footer>");
        out.println("<script>" + SCRIPT_API + "</script>");
        out.println("</body>");
        out.println("</html>");
    }

    public static String esc(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String param(HttpServletRequest req, String nombre) {
        String valor = req.getParameter(nombre);
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    public static Long id(HttpServletRequest req) {
        String valor = param(req, "id");
        return (valor == null) ? null : Long.parseLong(valor);
    }

    public static String error(String texto) {
        return "<div class='error'>" + esc(texto) + "</div>";
    }
}

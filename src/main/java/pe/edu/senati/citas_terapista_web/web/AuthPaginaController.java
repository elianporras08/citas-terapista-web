package pe.edu.senati.citas_terapista_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_terapista_web.comun.Sesion;
import pe.edu.senati.citas_terapista_web.dao.UsuarioDao;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioSesion;

/** Login, cierre de sesión e inicio con Thymeleaf. */
@Controller
public class AuthPaginaController {

    private final UsuarioDao dao;

    public AuthPaginaController(UsuarioDao dao) {
        this.dao = dao;
    }

    @GetMapping("/")
    public String inicio() {
        return "inicio";
    }

    @GetMapping("/login")
    public String formulario(@RequestParam(required = false) String salio, Model model) {
        if (salio != null) {
            model.addAttribute("mensaje", "Cerraste sesión.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String entrar(@RequestParam String email, @RequestParam String password,
            HttpServletRequest req, Model model) {
        UsuarioLogin u = dao.buscarPorEmail(email == null ? "" : email.trim())
                .filter(x -> x.password().equals(password))
                .orElse(null);
        if (u == null || !Boolean.TRUE.equals(u.activo())) {
            model.addAttribute("error", "Correo o contraseña incorrectos, o usuario inactivo");
            model.addAttribute("email", email);
            return "login";
        }
        HttpSession sesion = req.getSession(true);
        sesion.setAttribute(Sesion.USUARIO, new UsuarioSesion(u.id(), u.email(), u.rol()));
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String salir(HttpServletRequest req, RedirectAttributes redirect) {
        HttpSession sesion = req.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
        redirect.addFlashAttribute("mensaje", "Cerraste sesión.");
        return "redirect:/login";
    }
}

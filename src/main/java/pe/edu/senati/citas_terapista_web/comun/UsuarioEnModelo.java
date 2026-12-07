package pe.edu.senati.citas_terapista_web.comun;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioSesion;

/** Pone el usuario de la sesión en todas las plantillas Thymeleaf (fragmentos.html :: menu). */
@ControllerAdvice
public class UsuarioEnModelo {

    @ModelAttribute("usuario")
    public UsuarioSesion usuario(HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        return sesion == null ? null : (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);
    }
}

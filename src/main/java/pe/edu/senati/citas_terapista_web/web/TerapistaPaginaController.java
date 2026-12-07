package pe.edu.senati.citas_terapista_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import pe.edu.senati.citas_terapista_web.service.TerapistaService;

/** Páginas de terapistas (base para el Integrante 2). */
@Controller
@RequestMapping("/terapistas")
public class TerapistaPaginaController {

    private final TerapistaService service;

    public TerapistaPaginaController(TerapistaService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "false") boolean activos, Model model) {
        model.addAttribute("terapistas", service.listar(activos));
        model.addAttribute("activos", activos);
        return "terapistas/lista";
    }
}

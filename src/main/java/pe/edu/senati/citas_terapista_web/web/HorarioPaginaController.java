package pe.edu.senati.citas_terapista_web.web;

import java.time.LocalTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.senati.citas_terapista_web.dao.HorarioDao;
import pe.edu.senati.citas_terapista_web.modelo.Horario;

/** Páginas de horarios con Thymeleaf (incluye /horarios/{id}/editar usado por hibernate.html). */
@Controller
@RequestMapping("/horarios")
public class HorarioPaginaController {

    private final HorarioDao dao;

    public HorarioPaginaController(HorarioDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) Long terapistaId, Model model) {
        model.addAttribute("horarios", dao.listar(terapistaId));
        model.addAttribute("terapistaId", terapistaId);
        return "horarios/lista";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Horario x = dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el horario " + id));
        model.addAttribute("x", x);
        return "horarios/editar";
    }

    @PostMapping("/{id}")
    public String guardar(@PathVariable Long id,
            @RequestParam Long terapistaId,
            @RequestParam Integer diaSemana,
            @RequestParam LocalTime horaInicio,
            @RequestParam LocalTime horaFin,
            RedirectAttributes redirect) {
        Horario datos = new Horario();
        datos.setTerapistaId(terapistaId);
        datos.setDiaSemana(diaSemana);
        datos.setHoraInicio(horaInicio);
        datos.setHoraFin(horaFin);
        if (!dao.actualizar(id, datos)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el horario " + id);
        }
        redirect.addFlashAttribute("mensaje", "Horario actualizado");
        return "redirect:/horarios/" + id + "/editar";
    }
}

package pe.edu.senati.citas_terapista_web.web;

import java.time.LocalDate;
import java.util.List;   // reto 4

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.senati.citas_terapista_web.dao.ClienteDao;
import pe.edu.senati.citas_terapista_web.dao.TerapistaDao;
import pe.edu.senati.citas_terapista_web.dto.CitaForm;
import pe.edu.senati.citas_terapista_web.dto.ReporteDTO;   // reto 4
import pe.edu.senati.citas_terapista_web.service.CitaService;

/** Páginas de citas (base para el Integrante 4). */
@Controller
@RequestMapping("/citas")
public class CitaPaginaController {

    private final CitaService service;
    private final ClienteDao clienteDao;
    private final TerapistaDao terapistaDao;

    public CitaPaginaController(CitaService service, ClienteDao clienteDao, TerapistaDao terapistaDao) {
        this.service = service;
        this.clienteDao = clienteDao;
        this.terapistaDao = terapistaDao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model) {
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        model.addAttribute("citas", service.listar(dia));
        model.addAttribute("fecha", dia);
        return "citas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new CitaForm());
        cargarListas(model);
        return "citas/nuevo";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute("form") CitaForm form, BindingResult errores,
            Model model, RedirectAttributes redirect) {
        if (!errores.hasErrors()) {
            try {
                service.crear(form.aDTO());
                redirect.addFlashAttribute("mensaje", "Guardado");
                return "redirect:/citas";
            } catch (ResponseStatusException e) {
                errores.reject("guardar", e.getReason());
            }
        }
        cargarListas(model);
        return "citas/nuevo";
    }

    @PostMapping("/{id}/atender")
    public String atender(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.atender(id);
            redirect.addFlashAttribute("mensaje", "Listo: atender");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/citas";
    }

    /** Opciones de los <select>. */
    private void cargarListas(Model model) {
        model.addAttribute("clientes", clienteDao.listar(null));
        model.addAttribute("terapistas", terapistaDao.listar(true));
    }

    /**
     * Reto 4 · GET /citas/reporte: el reporte con SQL nativo, en una tabla con barras.
     * El controlador calcula el máximo; la plantilla dibuja cada barra con th:style.
     */
    @GetMapping("/reporte")
    public String reporte(Model model) {
        List<ReporteDTO> filas = service.reporte();
        long maximo = filas.stream().mapToLong(ReporteDTO::cantidad).max().orElse(1);
        model.addAttribute("filas", filas);
        model.addAttribute("maximo", Math.max(maximo, 1));
        return "citas/reporte";
    }
}
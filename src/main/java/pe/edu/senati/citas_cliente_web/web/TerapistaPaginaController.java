package pe.edu.senati.citas_cliente_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_cliente_web.service.ServicioService;
import pe.edu.senati.citas_cliente_web.service.TerapistaService;

/** Páginas de terapistas. */
@Controller
@RequestMapping("/terapistas")
public class TerapistaPaginaController {

    private final TerapistaService service;
    private final ServicioService servicioService;   // reto 4: opciones del <select>

    public TerapistaPaginaController(TerapistaService service, ServicioService servicioService) {
        this.service = service;
        this.servicioService = servicioService;
    }

    @GetMapping
    public String lista(@RequestParam(defaultValue = "false") boolean activos, Model model) {
        model.addAttribute("terapistas", service.listar(activos));
        model.addAttribute("activos", activos);
        return "terapistas/lista";
    }

    /** Reto 4: la página trae los datos Y sus servicios; Thymeleaf arma todo en el servidor. */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("x", service.buscar(id));
        model.addAttribute("servicios", service.servicios(id));   // reto 4: ya no los pide fetch
        model.addAttribute("todos", servicioService.listar());
        return "terapistas/detalle";
    }

    /** Reto 4 · Agregar: un formulario POST. El service llama al DAO y Hibernate hace el INSERT en la tabla intermedia. */
    @PostMapping("/{id}/servicios")
    public String agregarServicio(@PathVariable Long id, @RequestParam Long servicioId, RedirectAttributes redirect) {
        try {
            service.agregarServicio(id, servicioId);
            redirect.addFlashAttribute("mensaje", "Servicio agregado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/terapistas/" + id;
    }

    /** Reto 4 · Quitar: otro POST (un formulario no envía DELETE). Hibernate hace el DELETE en la tabla intermedia. */
    @PostMapping("/{id}/servicios/{servicioId}/quitar")
    public String quitarServicio(@PathVariable Long id, @PathVariable Long servicioId, RedirectAttributes redirect) {
        try {
            service.quitarServicio(id, servicioId);
            redirect.addFlashAttribute("mensaje", "Servicio quitado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/terapistas/" + id;
    }
}

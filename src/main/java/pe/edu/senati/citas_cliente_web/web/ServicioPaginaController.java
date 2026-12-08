package pe.edu.senati.citas_cliente_web.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;
import pe.edu.senati.citas_cliente_web.service.ServicioService;

/** Páginas de servicios con Thymeleaf. */
@Controller
@RequestMapping("/servicios")
public class ServicioPaginaController {

    private final ServicioService service;

    public ServicioPaginaController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("servicios", service.listar());
        return "servicios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("modo", "nuevo");
        return "servicios/form";
    }

    @PostMapping
    public String crear(@ModelAttribute Servicio servicio, RedirectAttributes redirect) {
        try {
            service.crear(servicio);
            redirect.addFlashAttribute("mensaje", "Servicio creado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/servicios/nuevo";
        }
        return "redirect:/servicios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("servicio", service.buscar(id));
        model.addAttribute("modo", "editar");
        return "servicios/form";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @ModelAttribute Servicio servicio, RedirectAttributes redirect) {
        try {
            service.actualizar(id, servicio);
            redirect.addFlashAttribute("mensaje", "Servicio actualizado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
            return "redirect:/servicios/" + id + "/editar";
        }
        return "redirect:/servicios";
    }

    @PostMapping("/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.borrar(id);
            redirect.addFlashAttribute("mensaje", "Servicio eliminado");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/servicios";
    }
}

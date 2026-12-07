package pe.edu.senati.citas_cliente_web.web;

import java.time.LocalDate;
import java.util.List;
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
import pe.edu.senati.citas_cliente_web.dao.ClienteDao;
import pe.edu.senati.citas_cliente_web.dao.ServicioDao;
import pe.edu.senati.citas_cliente_web.dao.TerapistaDao;
import pe.edu.senati.citas_cliente_web.dto.CitaForm;
import pe.edu.senati.citas_cliente_web.dto.ReporteDTO;
import pe.edu.senati.citas_cliente_web.service.CitaService;

/** Páginas de citas. */
@Controller
@RequestMapping("/citas")
public class CitaPaginaController {

    private final CitaService service;
    private final ClienteDao clienteDao;
    private final TerapistaDao terapistaDao;
    private final ServicioDao servicioDao;

    public CitaPaginaController(CitaService service, ClienteDao clienteDao, TerapistaDao terapistaDao, ServicioDao servicioDao) {
        this.service = service;
        this.clienteDao = clienteDao;
        this.terapistaDao = terapistaDao;
        this.servicioDao = servicioDao;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, Model model) {
        model.addAttribute("citas", service.listar(fecha == null ? LocalDate.now() : fecha));
        model.addAttribute("fecha", fecha == null ? LocalDate.now() : fecha);
        return "citas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        CitaForm form = new CitaForm();
        model.addAttribute("form", form);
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
                errores.reject("guardar", e.getReason());   // error de todo el formulario, no de un campo
            }
        }
        cargarListas(model);
        return "citas/nuevo";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.cancelar(id);
            redirect.addFlashAttribute("mensaje", "Listo: cancelar");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/citas";
    }

    /** Opciones de los <select>. */
    private void cargarListas(Model model) {
        model.addAttribute("clientes", clienteDao.listar(null));
        model.addAttribute("terapistas", terapistaDao.listar(true));
        model.addAttribute("servicios", servicioDao.listar());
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

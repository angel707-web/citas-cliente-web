package pe.edu.senati.citas_cliente_web.web;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteForm;
import pe.edu.senati.citas_cliente_web.dto.ResumenDTO;
import pe.edu.senati.citas_cliente_web.service.ClienteService;

/** Páginas de clientes. */
@Controller
@RequestMapping("/clientes")
public class ClientePaginaController {

    private final ClienteService service;

    public ClientePaginaController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String dni, Model model) {
        model.addAttribute("clientes", service.listar(dni));
        model.addAttribute("dni", dni);
        return "clientes/lista";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        cargarDetalle(id, model);
        model.addAttribute("form", new AntecedenteForm());
        return "clientes/detalle";
    }

    @PostMapping("/{id}/antecedentes")
    public String agregarAntecedente(@PathVariable Long id,
                                     @Valid @ModelAttribute("form") AntecedenteForm form,
                                     BindingResult errores,
                                     Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            cargarDetalle(id, model);
            return "clientes/detalle";
        }
        service.agregarAntecedente(id, form);
        redirect.addFlashAttribute("mensaje", "Guardado");
        return "redirect:/clientes/" + id;
    }

    private void cargarDetalle(Long id, Model model) {
        model.addAttribute("x", service.buscar(id));
        model.addAttribute("antecedentes", service.antecedentes(id));
    }

    /**
     * Reto 4 · GET /clientes/resumen: cada cliente con su cantidad de antecedentes, en UNA consulta (sin N+1).
     * Antes: un servlet con un for y out.println. Ahora: el Model y una plantilla.
     */
    @GetMapping("/resumen")
    public String resumen(Model model) {
        List<ResumenDTO> filas = service.resumen();
        model.addAttribute("filas", filas);
        model.addAttribute("total", filas.stream().mapToLong(ResumenDTO::cantidad).sum());
        return "clientes/resumen";
    }
}

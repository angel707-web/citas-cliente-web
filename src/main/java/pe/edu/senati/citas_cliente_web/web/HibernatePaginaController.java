package pe.edu.senati.citas_cliente_web.web;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.senati.citas_cliente_web.dao.HibernateDao;

/**
 * Reto 4: la página de Hibernate del reto 3, ahora con Thymeleaf.
 * Antes: HibernateWebServlet armaba el HTML con out.println. Ahora el controlador solo llena el Model.
 */
@Controller
@RequestMapping("/hibernate")
public class HibernatePaginaController {

    /** Una fila de la tabla: el texto, el valor y qué significa. Un record se lee en la plantilla con f.texto(). */
    public record Fila(String texto, Object valor, String significado) {
    }

    private final HibernateDao dao;

    public HibernatePaginaController(HibernateDao dao) {
        this.dao = dao;
    }

    @GetMapping
    public String ver(Model model) {
        Map<String, Object> d = dao.resumen();
        model.addAttribute("filas", List.of(
                new Fila("Consultas SQL", d.get("consultasSql"), "cada select, insert o update que fue a la base de datos"),
                new Fila("Entidades cargadas", d.get("entidadesCargadas"), "objetos que Hibernate armó a partir de filas"),
                new Fila("Guardados en la caché", d.get("cache2Guardados"), "entidades que entraron a la caché de segundo nivel"),
                new Fila("Aciertos de caché", d.get("cache2Aciertos"), "veces que NO fue a la base porque ya lo tenía"),
                new Fila("Fallos de caché", d.get("cache2Fallos"), "veces que lo buscó en la caché y no estaba")));
        model.addAttribute("primer", dao.primerNivel(1L));
        return "hibernate";
    }

    /** El botón Reiniciar es un formulario POST: se reinicia y se vuelve con un mensaje (flash). */
    @PostMapping("/reiniciar")
    public String reiniciar(RedirectAttributes redirect) {
        dao.reiniciar();
        redirect.addFlashAttribute("mensaje", "Contadores en cero");
        return "redirect:/hibernate";
    }
}

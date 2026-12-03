package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.dao.ClienteDao;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_cliente_web.dto.ResumenDTO;
import pe.edu.senati.citas_cliente_web.modelo.Cliente;

/**
 * Páginas de clientes escritas con out.println (sin Thymeleaf):
 *   GET  /web/clientes                 lista
 *   GET  /web/clientes/nuevo           formulario
 *   POST /web/clientes/nuevo           guarda y redirige a la lista
 *   GET  /web/clientes/antecedentes?id=1  reto 3: sus antecedentes (join fetch)
 *   POST /web/clientes/antecedentes?id=1  reto 3: agrega uno (cascade)
 *   GET  /web/clientes/resumen         reto 3: cantidad por cliente, sin N+1
 */
@WebServlet("/web/clientes/*")
public class ClienteWebServlet extends HttpServlet {

    private final ClienteDao dao;

    public ClienteWebServlet(ClienteDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/antecedentes".equals(req.getPathInfo())) {
                antecedentes(req, resp, null);
            } else if ("/resumen".equals(req.getPathInfo())) {
                resumen(req, resp);
            } else if ("/nuevo".equals(req.getPathInfo())) {
                Html.enviar(req, resp, "Nuevo: cliente", formulario(new Cliente()));
            } else {
                lista(req, resp);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Clientes", Html.error("Revisa el filtro: el número o la fecha no tiene un formato válido"));
        }
    }

    /** POST /web/clientes/nuevo: los datos llegan como parámetros del formulario. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/antecedentes".equals(req.getPathInfo())) {  // reto 3
            agregarAntecedente(req, resp);
            return;
        }
        Cliente cliente = new Cliente();
        try {
            leer(req, cliente);
            validar(cliente);
            dao.crear(cliente);
            resp.sendRedirect("/web/clientes?ok");  // POST-Redirect-GET: F5 no lo guarda dos veces
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Nuevo: cliente", Html.error("Revisa los números y las fechas") + formulario(cliente));
        } catch (IllegalArgumentException e) {
            Html.enviar(req, resp, "Nuevo: cliente", Html.error(e.getMessage()) + formulario(cliente));
        } catch (DataIntegrityViolationException e) {
            Html.enviar(req, resp, "Nuevo: cliente", Html.error("Ya existe un cliente con ese DNI") + formulario(cliente));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String filtro = Html.param(req, "dni");
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label>DNI (empieza con)</label><input type=\"text\" name=\"dni\" value=\"" + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/clientes\">Quitar filtro</a></form>");
        html.append("<a class=\"boton\" href=\"/web/clientes/nuevo\">Nuevo</a> <a class=\"boton\" href=\"/web/clientes/resumen\">Resumen</a>");
        html.append("<table><tr><th>Id</th><th>Nombres</th><th>Apellidos</th><th>DNI</th><th>Fecha de nacimiento</th><th>Teléfono</th><th>Correo</th><th>Acción</th></tr>");
        for (Cliente cliente : dao.listar(filtro)) {
            html.append("<tr><td>" + cliente.getId() + "</td>"
                    + "<td>" + Html.esc(cliente.getNombres()) + "</td>"
                    + "<td>" + Html.esc(cliente.getApellidos()) + "</td>"
                    + "<td>" + Html.esc(cliente.getDni()) + "</td>"
                    + "<td>" + Html.esc(cliente.getFechaNacimiento()) + "</td>"
                    + "<td>" + Html.esc(cliente.getTelefono()) + "</td>"
                    + "<td>" + Html.esc(cliente.getCorreo()) + "</td>"
                    + "<td><a href=\"/web/clientes/antecedentes?id=" + cliente.getId() + "\">Antecedentes</a></td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Clientes", html.toString());
    }

    /** Muestra el formulario; si hubo un error, con los datos que ya se escribieron. */
    private String formulario(Cliente cliente) {
        return "<form method=\"post\" action=\"/web/clientes/nuevo\">"
                + "<label>Nombres</label><input type=\"text\" name=\"nombres\" value=\"" + Html.esc(cliente.getNombres()) + "\">"
                + "<label>Apellidos</label><input type=\"text\" name=\"apellidos\" value=\"" + Html.esc(cliente.getApellidos()) + "\">"
                + "<label>DNI</label><input type=\"text\" name=\"dni\" value=\"" + Html.esc(cliente.getDni()) + "\">"
                + "<label>Fecha de nacimiento</label><input type=\"date\" name=\"fechaNacimiento\" value=\"" + Html.esc(cliente.getFechaNacimiento()) + "\">"
                + "<label>Teléfono</label><input type=\"text\" name=\"telefono\" value=\"" + Html.esc(cliente.getTelefono()) + "\">"
                + "<label>Correo</label><input type=\"email\" name=\"correo\" value=\"" + Html.esc(cliente.getCorreo()) + "\">"
                + "<br><button>Guardar</button> <a href=\"/web/clientes\">Cancelar</a></form>";
    }

    /** Cada campo llega como texto: hay que convertirlo a su tipo a mano. */
    private void leer(HttpServletRequest req, Cliente cliente) {
        cliente.setNombres(Html.param(req, "nombres"));
        cliente.setApellidos(Html.param(req, "apellidos"));
        cliente.setDni(Html.param(req, "dni"));
        String fechaNacimiento = Html.param(req, "fechaNacimiento");
        cliente.setFechaNacimiento(fechaNacimiento == null ? null : LocalDate.parse(fechaNacimiento));
        cliente.setTelefono(Html.param(req, "telefono"));
        cliente.setCorreo(Html.param(req, "correo"));
    }

    /** Las mismas reglas que ClienteServlet: repetidas. En la clase 4 la capa service evita esta copia. */
    private void validar(Cliente cliente) {
        if (cliente.getNombres() == null || cliente.getNombres().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Nombres");
        }
        if (cliente.getNombres() != null && cliente.getNombres().length() > 60) {
            throw new IllegalArgumentException("Nombres: máximo 60 caracteres");
        }
        if (cliente.getApellidos() == null || cliente.getApellidos().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Apellidos");
        }
        if (cliente.getApellidos() != null && cliente.getApellidos().length() > 60) {
            throw new IllegalArgumentException("Apellidos: máximo 60 caracteres");
        }
        if (cliente.getDni() == null || cliente.getDni().isBlank()) {
            throw new IllegalArgumentException("Falta el campo DNI");
        }
        if (cliente.getDni() != null && !cliente.getDni().matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
        }
        if (cliente.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha de nacimiento");
        }
        if (cliente.getFechaNacimiento() != null && !cliente.getFechaNacimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha de nacimiento: debe ser una fecha pasada");
        }
        if (cliente.getTelefono() != null && cliente.getTelefono().length() > 15) {
            throw new IllegalArgumentException("Teléfono: máximo 15 caracteres");
        }
        if (cliente.getCorreo() != null && cliente.getCorreo().length() > 100) {
            throw new IllegalArgumentException("Correo: máximo 100 caracteres");
        }
        if (cliente.getCorreo() != null && !cliente.getCorreo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Correo: no es un correo válido");
        }
    }

    /**
     * Reto 3 · GET /web/clientes/antecedentes?id=1: el cliente y sus antecedentes.
     * dao.antecedentes(id) usa join fetch: UNA sola consulta, aunque tenga muchos.
     */
    private void antecedentes(HttpServletRequest req, HttpServletResponse resp, String error) throws IOException {
        Long id = Html.id(req);
        Cliente cliente = id == null ? null : dao.buscar(id).orElse(null);
        if (cliente == null) {
            resp.setStatus(404);
            Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
            return;
        }
        StringBuilder html = new StringBuilder(error == null ? "" : Html.error(error));
        html.append("<table><tr><th>Id</th><th>Fecha (vacía = hoy)</th><th>Descripción</th></tr>");
        for (AntecedenteDTO a : dao.antecedentes(id)) {
            html.append("<tr><td>" + a.id() + "</td>"
                    + "<td>" + Html.esc(a.fecha()) + "</td>"
                    + "<td>" + Html.esc(a.descripcion()) + "</td>"
                    + "</tr>");
        }
        html.append("</table>");
        html.append("<h2>Agregar antecedente</h2><form method=\"post\" action=\"/web/clientes/antecedentes?id=" + id + "\">"
                + "<label>Descripción</label><input type=\"text\" name=\"descripcion\">"
                + "<br><button>Agregar</button></form>");
        html.append(" <a class=\"boton\" href=\"/web/clientes\">Volver</a>");
        Html.enviar(req, resp, "Antecedentes: " + cliente.getNombres() + " " + cliente.getApellidos(), html.toString());
    }

    /** Reto 3 · POST /web/clientes/antecedentes?id=1: cascade = ALL, el DAO no llama a persist para el hijo. */
    private void agregarAntecedente(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = Html.id(req);
            String descripcion = Html.param(req, "descripcion");
            AntecedenteDTO datos = new AntecedenteDTO(null, null, descripcion);  // la fecha la pone el DAO
            validarAntecedente(datos);
            if (id == null || dao.agregarAntecedente(id, datos).isEmpty()) {
                resp.setStatus(404);
                Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
                return;
            }
            resp.sendRedirect("/web/clientes/antecedentes?id=" + id + "&ok");  // POST-Redirect-GET
        } catch (NumberFormatException | DateTimeParseException e) {
            antecedentes(req, resp, "Revisa los números y las fechas");
        } catch (IllegalArgumentException e) {
            antecedentes(req, resp, e.getMessage());
        }
    }

    /** Las mismas reglas que ClienteServlet aplica al hijo: repetidas (en la clase 4, @Valid). */
    private void validarAntecedente(AntecedenteDTO datos) {
        if (datos.descripcion() == null || datos.descripcion().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Descripción");
        }
        if (datos.descripcion() != null && datos.descripcion().length() > 2000) {
            throw new IllegalArgumentException("Descripción: máximo 2000 caracteres");
        }
    }

    /** Reto 3 · GET /web/clientes/resumen: cada cliente con su cantidad de antecedentes, en UNA consulta (sin N+1). */
    private void resumen(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder html = new StringBuilder("<p>Mira la consola: un solo select con <code>left join</code> y <code>count</code>.</p>");
        html.append("<table><tr><th>Id</th><th>Cliente</th><th>Antecedentes</th></tr>");
        for (ResumenDTO fila : dao.resumen()) {
            html.append("<tr><td>" + fila.id() + "</td><td>" + Html.esc(fila.nombre()) + "</td><td>" + fila.cantidad() + "</td></tr>");
        }
        html.append("</table> <a class=\"boton\" href=\"/web/clientes\">Volver</a>");
        Html.enviar(req, resp, "Resumen de clientes", html.toString());
    }
}

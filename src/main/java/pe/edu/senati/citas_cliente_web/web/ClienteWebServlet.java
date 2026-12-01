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
import pe.edu.senati.citas_cliente_web.modelo.Cliente;

/**
 * Páginas de clientes escritas con out.println (sin Thymeleaf):
 * GET  /web/clientes       lista
 * GET  /web/clientes/nuevo formulario
 * POST /web/clientes/nuevo guarda y redirige a la lista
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
            if ("/nuevo".equals(req.getPathInfo())) {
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
        Cliente cliente = new Cliente();
        try {
            leer(req, cliente);
            validar(cliente);
            dao.crear(cliente);
            resp.sendRedirect("/web/clientes?ok"); // POST-Redirect-GET: F5 no lo guarda dos veces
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
        html.append("<form method=\"get\"><label>DNI (empieza con)</label><input type=\"text\" name=\"dni\" value=\""
                + Html.esc(filtro) + "\"><button>Filtrar</button> <a href=\"/web/clientes\">Quitar filtro</a></form>");
        html.append("<a class=\"boton\" href=\"/web/clientes/nuevo\">Nuevo</a>");
        html.append("<table><tr><th>Id</th><th>Nombres</th><th>Apellidos</th><th>DNI</th><th>Fecha de nacimiento</th><th>Teléfono</th><th>Correo</th></tr>");
        for (Cliente cliente : dao.listar(filtro)) {
            html.append("<tr><td>" + Html.esc(cliente.getId()) + "</td>"
                    + "<td>" + Html.esc(cliente.getNombres()) + "</td>"
                    + "<td>" + Html.esc(cliente.getApellidos()) + "</td>"
                    + "<td>" + Html.esc(cliente.getDni()) + "</td>"
                    + "<td>" + Html.esc(cliente.getFechaNacimiento()) + "</td>"
                    + "<td>" + Html.esc(cliente.getTelefono()) + "</td>"
                    + "<td>" + Html.esc(cliente.getCorreo()) + "</td>"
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
}

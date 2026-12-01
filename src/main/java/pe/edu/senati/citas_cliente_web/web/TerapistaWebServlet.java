package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.dao.TerapistaDao;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

/**
 * Páginas de terapistas escritas con out.println (sin Thymeleaf):
 *   GET /web/terapistas             lista
 *   GET /web/terapistas/editar?id=5 formulario (al guardar: PUT /api/terapistas/5 con fetch)
 */
@WebServlet("/web/terapistas/*")
public class TerapistaWebServlet extends HttpServlet {

    private final TerapistaDao dao;

    public TerapistaWebServlet(TerapistaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/editar".equals(req.getPathInfo())) {
                editar(req, resp);
            } else {
                lista(req, resp);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Terapistas", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean filtro = "true".equals(req.getParameter("activos"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label><input type=\"checkbox\" name=\"activos\" value=\"true\"" + (filtro ? " checked" : "") + "> Solo activos</label><button>Filtrar</button></form>");
        html.append("<table><tr><th>Id</th><th>Nombres</th><th>Apellidos</th><th>DNI</th><th>Teléfono</th><th>Activo</th><th>Acción</th></tr>");
        for (Terapista terapista : dao.listar(filtro)) {
            html.append("<tr><td>" + terapista.getId() + "</td>"
                    + "<td>" + Html.esc(terapista.getNombres()) + "</td>"
                    + "<td>" + Html.esc(terapista.getApellidos()) + "</td>"
                    + "<td>" + Html.esc(terapista.getDni()) + "</td>"
                    + "<td>" + Html.esc(terapista.getTelefono()) + "</td>"
                    + "<td>" + Html.esc(terapista.getActivo()) + "</td>"
                    + "<td><a href=\"/web/terapistas/editar?id=" + terapista.getId() + "\">Editar</a></td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Terapistas", html.toString());
    }

    /** Formulario con los datos actuales. Al guardar, el JavaScript envía PUT /api/terapistas/{id} con fetch. */
    private void editar(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = Html.id(req);
        Terapista terapista = id == null ? null : dao.buscar(id).orElse(null);
        if (terapista == null) {
            resp.setStatus(404);
            Html.enviar(req, resp, "No encontrado", Html.error("No existe ese registro"));
            return;
        }
        String html = "<form onsubmit=\"event.preventDefault(); "
                + "api('PUT', '/api/terapistas/" + id + "', datosDe(this), '/web/terapistas?ok')\">"
                + "<label>Teléfono</label><input type=\"text\" name=\"telefono\" value=\"" + Html.esc(terapista.getTelefono()) + "\">"
                + "<label><input type=\"checkbox\" name=\"activo\"" + (Boolean.TRUE.equals(terapista.getActivo()) ? " checked" : "") + "> Activo</label>"
                + "<br><button>Guardar</button> <a href=\"/web/terapistas\">Cancelar</a></form>";
        Html.enviar(req, resp, "Editar: " + terapista.getNombres() + " " + terapista.getApellidos(), html);
    }
}

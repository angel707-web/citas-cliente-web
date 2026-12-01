package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.dao.ServicioDao;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/**
 * Páginas de servicios escritas con out.println (sin Thymeleaf):
 *   GET /web/servicios          lista
 *   GET /web/servicios?id=5     detalle  (botón: DELETE /api/servicios/5 con fetch)
 */
@WebServlet("/web/servicios")
public class ServicioWebServlet extends HttpServlet {

    private final ServicioDao dao;

    public ServicioWebServlet(ServicioDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = Html.id(req);
            if (id == null) {
                lista(req, resp);
            } else {
                detalle(req, resp, id);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Servicios", Html.error("Revisa la URL: el número o la fecha no tiene un formato válido"));
        }
    }

    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<table><tr><th>Id</th><th>Título</th><th>Costo (S/)</th><th>Duración (minutos)</th><th>Activo</th><th>Acción</th></tr>");
        for (Servicio servicio : dao.listar()) {
            html.append("<tr><td>" + servicio.getId() + "</td>"
                    + "<td>" + Html.esc(servicio.getTitulo()) + "</td>"
                    + "<td>" + Html.esc(servicio.getCosto()) + "</td>"
                    + "<td>" + Html.esc(servicio.getDuracion()) + "</td>"
                    + "<td>" + Html.esc(servicio.getActivo()) + "</td>"
                    + "<td><a href=\"/web/servicios?id=" + servicio.getId() + "\">Ver</a></td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Servicios", html.toString());
    }

    private void detalle(HttpServletRequest req, HttpServletResponse resp, Long id) throws IOException {
        Servicio servicio = dao.buscar(id).orElse(null);
        if (servicio == null) {
            resp.setStatus(404);
            Html.enviar(req, resp, "No encontrado", Html.error("No existe el servicio " + id));
            return;
        }
        StringBuilder html = new StringBuilder("<table>"
                + "<tr><th>Id</th><td>" + servicio.getId() + "</td></tr>"
                + "<tr><th>Título</th><td>" + Html.esc(servicio.getTitulo()) + "</td></tr>"
                + "<tr><th>Descripción</th><td>" + Html.esc(servicio.getDescripcion()) + "</td></tr>"
                + "<tr><th>Costo (S/)</th><td>" + Html.esc(servicio.getCosto()) + "</td></tr>"
                + "<tr><th>Duración (minutos)</th><td>" + Html.esc(servicio.getDuracion()) + "</td></tr>"
                + "<tr><th>Foto (URL)</th><td>" + Html.esc(servicio.getFoto()) + "</td></tr>"
                + "<tr><th>Activo</th><td>" + Html.esc(servicio.getActivo()) + "</td></tr>"
                + "</table>");
        // DELETE con fetch: un formulario no puede enviar DELETE
        html.append("<button class=\"peligro\" onclick=\"if (confirm('¿Desactivar este registro?')) "
                + "api('DELETE', '/api/servicios/" + id + "', null, '/web/servicios?ok')\">Desactivar</button>");
        html.append(" <a class=\"boton\" href=\"/web/servicios\">Volver</a>");
        Html.enviar(req, resp, servicio.getTitulo(), html.toString());
    }
}

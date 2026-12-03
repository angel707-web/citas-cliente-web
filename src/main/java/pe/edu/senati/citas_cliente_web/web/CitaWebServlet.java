package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.dao.CitaDao;
import pe.edu.senati.citas_cliente_web.dto.CitaDTO;
import pe.edu.senati.citas_cliente_web.dto.ReporteDTO;

/**
 * Páginas de citas escritas con out.println (sin Thymeleaf):
 * GET /web/citas?fecha=... lista con filtro (clase 3: con el DTO)
 * GET /web/citas/reporte   reto 3: el reporte con SQL nativo
 */
@WebServlet("/web/citas/*") // reto 3: también /reporte
public class CitaWebServlet extends HttpServlet {

    private final CitaDao dao;

    public CitaWebServlet(CitaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/reporte".equals(req.getPathInfo())) {
                reporte(req, resp);
            } else {
                lista(req, resp);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Citas", Html.error("Revisa el filtro: el número o la fecha no tiene un formato válido"));
        }
    }

    /** Clase 3: el DAO devuelve CitaDTO, con nombres en lugar de ids. Solo cambian los getters: cita.cliente() en vez de cita.getClienteId(). */
    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LocalDate filtro = Html.param(req, "fecha") == null ? LocalDate.now() : LocalDate.parse(Html.param(req, "fecha"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label>Día</label><input type=\"date\" name=\"fecha\" value=\"" + filtro + "\"><button>Ver ese día</button></form>");
        html.append("<p><a class=\"boton\" href=\"/web/citas/reporte\">Ver reporte: citas atendidas e ingresos por servicio</a></p>");
        html.append("<table><tr><th>Id</th><th>Fecha y hora</th><th>Estado</th><th>Valoración</th><th>Cliente</th><th>Terapista</th><th>Servicio</th><th>Acción</th></tr>");
        for (CitaDTO cita : dao.listar(filtro)) {
            html.append("<tr><td>" + cita.id() + "</td>"
                    + "<td>" + Html.esc(cita.horaProgramada()) + "</td>"
                    + "<td>" + Html.esc(cita.estado()) + "</td>"
                    + "<td>" + Html.esc(cita.valoracion()) + "</td>"
                    + "<td>" + Html.esc(cita.cliente()) + "</td>"
                    + "<td>" + Html.esc(cita.terapista()) + "</td>"
                    + "<td>" + Html.esc(cita.servicio()) + "</td>"
                    + "<td>" + ("RESERVADA".equals(cita.estado())
                        ? "<button onclick=\"api('PUT', '/api/citas/" + cita.id() + "/cancelar', null, location.href)\">Cancelar</button>"
                        : "") + "</td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Citas", html.toString());
    }

    /** El mismo SQL nativo que usa CitaDao.reporte(), para mostrarlo en la página. */
    private static final String SQL_REPORTE = """
            SELECT s.titulo, COUNT(*), SUM(s.costo) FROM citas c JOIN servicios s ON s.id = c.servicio_id
            WHERE c.estado = 'ATENDIDA' GROUP BY s.titulo ORDER BY 3 DESC
            """;

    /** Reto 3 - GET /web/citas/reporte: el reporte hecho con SQL nativo (createNativeQuery), en una tabla. */
    private void reporte(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder html = new StringBuilder("<table><tr><th>Nombre</th><th>Citas</th><th>Ingresos</th></tr>");
        for (ReporteDTO fila : dao.reporte()) {
            html.append("<tr><td>" + Html.esc(fila.nombre()) + "</td><td>" + fila.cantidad() + "</td>"
                    + "<td>" + Html.esc(fila.total()) + "</td></tr>");
        }
        html.append("</table>");
        html.append("<h2>El SQL nativo</h2><pre>" + Html.esc(SQL_REPORTE) + "</pre>");
        html.append(" <a class=\"boton\" href=\"/web/citas\">Volver</a>");
        Html.enviar(req, resp, "Citas atendidas e ingresos por servicio", html.toString());
    }
}

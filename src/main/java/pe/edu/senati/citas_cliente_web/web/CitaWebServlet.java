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
 * GET /web/citas?fecha=...  lista con filtro (clase 3: con el DTO)
 * GET /web/citas/ingresos   reporte de citas atendidas e ingresos por servicio
 */
@WebServlet({"/web/citas", "/web/citas/ingresos"})
public class CitaWebServlet extends HttpServlet {

    private final CitaDao dao;

    public CitaWebServlet(CitaDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("/web/citas/ingresos".equals(req.getServletPath())) {
                ingresos(req, resp);
                return;
            }
            lista(req, resp);
        } catch (NumberFormatException | DateTimeParseException e) {
            Html.enviar(req, resp, "Citas", Html.error("Revisa el filtro: el número o la fecha no tiene un formato válido"));
        }
    }

    /** Clase 3: el DAO devuelve CitaDTO, con nombres en lugar de ids. Solo cambian los getters: cita.cliente() en vez de cita.getClienteId(). */
    private void lista(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        LocalDate filtro = Html.param(req, "fecha") == null ? LocalDate.now() : LocalDate.parse(Html.param(req, "fecha"));
        StringBuilder html = new StringBuilder();
        html.append("<form method=\"get\"><label>Día</label><input type=\"date\" name=\"fecha\" value=\"" + filtro + "\"><button>Ver ese día</button></form>");
        html.append("<a class=\"boton\" href=\"/web/citas/ingresos\">Ver ingresos</a>");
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

    private void ingresos(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<a class=\"boton\" href=\"/web/citas\">Volver a citas</a>");
        html.append("<table><tr><th>Servicio</th><th>Citas atendidas</th><th>Ingresos (S/)</th></tr>");
        for (ReporteDTO fila : dao.reporte()) {
            html.append("<tr><td>" + Html.esc(fila.nombre()) + "</td>"
                    + "<td>" + Html.esc(fila.cantidad()) + "</td>"
                    + "<td>" + Html.esc(fila.total()) + "</td>"
                    + "</tr>");
        }
        html.append("</table>");
        Html.enviar(req, resp, "Ingresos por servicio", html.toString());
    }
}

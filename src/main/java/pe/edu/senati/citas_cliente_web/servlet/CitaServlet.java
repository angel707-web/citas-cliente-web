package pe.edu.senati.citas_cliente_web.servlet;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_cliente_web.comun.Json;
import pe.edu.senati.citas_cliente_web.dao.CitaDao;
import pe.edu.senati.citas_cliente_web.modelo.Cita;

/**
 * Servlet de citas:
 * GET  /api/citas?fecha=AAAA-MM-DD
 * GET  /api/citas/{id}
 * POST /api/citas
 * PUT  /api/citas/{id}/cancelar
 */
@WebServlet("/api/citas/*")
public class CitaServlet extends HttpServlet {

    private final CitaDao dao;
    private final Json json;

    public CitaServlet(CitaDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                LocalDate filtro = req.getParameter("fecha") == null
                    ? LocalDate.now()
                    : LocalDate.parse(req.getParameter("fecha"));
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                cita -> json.enviar(resp, 200, cita),
                () -> json.error(resp, 404, "No existe la cita " + id)
            );
        } catch (DateTimeParseException e) {
            json.error(resp, 400, "La fecha debe tener el formato AAAA-MM-DD");
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Cita cita = json.leer(req, Cita.class);
            validar(cita);
            json.enviar(resp, 201, dao.crear(cita));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "El terapista ya tiene una cita a esa hora");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.error(resp, 400, "Falta el id en la ruta: /api/citas/{id}");
                return;
            }
            if ("cancelar".equals(json.subruta(req))) {
                Cita actual = dao.buscar(id).orElse(null);
                if (actual == null) {
                    json.error(resp, 404, "No existe la cita " + id);
                } else if (!"RESERVADA".equals(actual.getEstado())) {
                    json.error(resp, 409, "Solo se puede cancelar si está RESERVADA; está " + actual.getEstado());
                } else {
                    dao.cambiarEstado(id, "CANCELADA");
                    json.enviar(resp, 200, dao.buscar(id).orElseThrow());
                }
                return;
            }
            json.error(resp, 404, "Usa PUT /api/citas/{id}/cancelar");
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    /** Con Servlets las validaciones se escriben a mano. */
    private void validar(Cita cita) {
        if (cita.getClienteId() == null) {
            throw new IllegalArgumentException("Falta el campo Cliente");
        }
        if (cita.getTerapistaId() == null) {
            throw new IllegalArgumentException("Falta el campo Terapista");
        }
        if (cita.getServicioId() == null) {
            throw new IllegalArgumentException("Falta el campo Servicio");
        }
        if (cita.getHoraProgramada() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha y hora");
        }
        if (cita.getHoraProgramada() != null && !cita.getHoraProgramada().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Fecha y hora: debe ser en el futuro");
        }
    }
}

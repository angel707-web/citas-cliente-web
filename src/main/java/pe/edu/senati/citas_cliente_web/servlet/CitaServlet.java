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
import pe.edu.senati.citas_cliente_web.dao.CitaRechazadaException;
import pe.edu.senati.citas_cliente_web.dto.CitaDTO;
import pe.edu.senati.citas_cliente_web.dto.CitaNuevaDTO;

/**
 * Servlet de citas (ahora con DTO):
 *
 * GET  /api/citas?fecha=AAAA-MM-DD
 * GET  /api/citas/{id}
 * POST /api/citas
 * PUT  /api/citas/{id}/cancelar
 * GET  /api/citas/ingresos         NUEVO: citas atendidas e ingresos por servicio (SQL nativo)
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
            if ("/ingresos".equals(req.getPathInfo())) {
                json.enviar(resp, 200, dao.reporte());
                return;
            }
            Long id = json.idDeRuta(req);
            if (id == null) {
                LocalDate filtro = req.getParameter("fecha") == null ? LocalDate.now() : LocalDate.parse(req.getParameter("fecha"));
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                    cita -> json.enviar(resp, 200, cita),
                    () -> json.error(resp, 404, "No existe la cita " + id));
        } catch (DateTimeParseException e) {
            json.error(resp, 400, "La fecha debe tener el formato AAAA-MM-DD");
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            CitaNuevaDTO datos = json.leer(req, CitaNuevaDTO.class);
            validar(datos);
            json.enviar(resp, 201, dao.crear(datos));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (CitaRechazadaException e) {
            json.error(resp, e.getEstado(), e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "El terapista ya tiene una cita a esa hora");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null || !"cancelar".equals(json.subruta(req))) {
                json.error(resp, 404, "Usa PUT /api/citas/{id}/cancelar");
                return;
            }
            CitaDTO actual = dao.buscar(id).orElse(null);
            if (actual == null) {
                json.error(resp, 404, "No existe la cita " + id);
            } else if (!"RESERVADA".equals(actual.estado())) {
                json.error(resp, 409, "Solo se puede cancelar si está RESERVADA; está " + actual.estado());
            } else {
                dao.cambiarEstado(id, "CANCELADA");
                json.enviar(resp, 200, dao.buscar(id).orElseThrow());
            }
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    private void validar(CitaNuevaDTO datos) {
        if (datos.clienteId() == null) {
            throw new IllegalArgumentException("Falta el campo Cliente");
        }
        if (datos.terapistaId() == null) {
            throw new IllegalArgumentException("Falta el campo Terapista");
        }
        if (datos.servicioId() == null) {
            throw new IllegalArgumentException("Falta el campo Servicio");
        }
        if (datos.horaProgramada() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha y hora");
        }
        if (datos.horaProgramada() != null && !datos.horaProgramada().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Fecha y hora: debe ser en el futuro");
        }
    }
}

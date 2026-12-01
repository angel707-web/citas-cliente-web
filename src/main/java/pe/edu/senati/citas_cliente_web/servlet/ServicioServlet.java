package pe.edu.senati.citas_cliente_web.servlet;

import java.math.BigDecimal;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_cliente_web.comun.Json;
import pe.edu.senati.citas_cliente_web.dao.ServicioDao;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/**
 * Servlet de servicios:
 *   GET    /api/servicios
 *   GET    /api/servicios/{id}
 *   POST   /api/servicios
 *   PUT    /api/servicios/{id}
 *   DELETE /api/servicios/{id}  (desactiva)
 */
@WebServlet("/api/servicios/*")
public class ServicioServlet extends HttpServlet {

    private final ServicioDao dao;
    private final Json json;

    public ServicioServlet(ServicioDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.enviar(resp, 200, dao.listar());
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                    servicio -> json.enviar(resp, 200, servicio),
                    () -> json.error(resp, 404, "No existe el servicio " + id));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Servicio servicio = json.leer(req, Servicio.class);
            validar(servicio);
            json.enviar(resp, 201, dao.crear(servicio));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "Ya existe un servicio con ese título");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.error(resp, 400, "Falta el id en la ruta: /api/servicios/{id}");
                return;
            }
            Servicio servicio = json.leer(req, Servicio.class);
            validar(servicio);
            if (!dao.actualizar(id, servicio)) {
                json.error(resp, 404, "No existe el servicio " + id);
                return;
            }
            json.enviar(resp, 200, dao.buscar(id).orElseThrow());
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "Ya existe un servicio con ese título");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null || !dao.borrar(id)) {
                json.error(resp, 404, "No existe el servicio " + id);
                return;
            }
            resp.setStatus(204);  // 204: hecho, sin contenido
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "No se puede borrar: otros registros lo usan");
        }
    }

    /** Con Servlets las validaciones se escriben a mano. */
    private void validar(Servicio servicio) {
        if (servicio.getTitulo() == null || servicio.getTitulo().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Título");
        }
        if (servicio.getTitulo() != null && servicio.getTitulo().length() > 80) {
            throw new IllegalArgumentException("Título: máximo 80 caracteres");
        }
        if (servicio.getDescripcion() != null && servicio.getDescripcion().length() > 255) {
            throw new IllegalArgumentException("Descripción: máximo 255 caracteres");
        }
        if (servicio.getCosto() == null) {
            throw new IllegalArgumentException("Falta el campo Costo (S/)");
        }
        if (servicio.getCosto() != null && servicio.getCosto().compareTo(new BigDecimal("0.0")) < 0) {
            throw new IllegalArgumentException("Costo (S/): no puede ser menor que 0.0");
        }
        if (servicio.getDuracion() == null) {
            throw new IllegalArgumentException("Falta el campo Duración (minutos)");
        }
        if (servicio.getDuracion() != null && (servicio.getDuracion() < 15 || servicio.getDuracion() > 180)) {
            throw new IllegalArgumentException("Duración (minutos): debe estar entre 15 y 180");
        }
        if (servicio.getFoto() != null && servicio.getFoto().length() > 255) {
            throw new IllegalArgumentException("Foto (URL): máximo 255 caracteres");
        }
    }
}

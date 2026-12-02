package pe.edu.senati.citas_cliente_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_cliente_web.comun.Json;
import pe.edu.senati.citas_cliente_web.dao.TerapistaDao;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

/**
 * Servlet de terapistas:
 *   GET    /api/terapistas?activos=true
 *   GET    /api/terapistas/{id}
 *   PUT    /api/terapistas/{id}
 *   GET    /api/terapistas/{id}/servicios         NUEVO
 *   PUT    /api/terapistas/{id}/servicios/{sId}   NUEVO
 *   DELETE /api/terapistas/{id}/servicios/{sId}   NUEVO
 */
@WebServlet("/api/terapistas/*")
public class TerapistaServlet extends HttpServlet {

    private final TerapistaDao dao;
    private final Json json;

    public TerapistaServlet(TerapistaDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                boolean filtro = "true".equals(req.getParameter("activos"));
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            if ("servicios".equals(json.subruta(req))) {
                if (dao.buscar(id).isEmpty()) {
                    json.error(resp, 404, "No existe el terapista " + id);
                } else {
                    json.enviar(resp, 200, dao.servicios(id));
                }
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                    terapista -> json.enviar(resp, 200, terapista),
                    () -> json.error(resp, 404, "No existe el terapista " + id));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id == null) {
                json.error(resp, 400, "Falta el id en la ruta: /api/terapistas/{id}");
                return;
            }
            Long sId = idSecundario(req);
            if (sId != null) {
                if (!dao.agregarServicio(id, sId)) {
                    json.error(resp, 404, "No existe el terapista o el servicio");
                    return;
                }
                json.enviar(resp, 200, dao.servicios(id));
                return;
            }
            Terapista terapista = json.leer(req, Terapista.class);
            validarCambio(terapista);
            if (!dao.actualizar(id, terapista)) {
                json.error(resp, 404, "No existe el terapista " + id);
                return;
            }
            json.enviar(resp, 200, dao.buscar(id).orElseThrow());
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "No se pudo guardar: un dato ya existe o un id no existe");
        }
    }

    /** Solo se revisan los campos que se pueden cambiar. */
    private void validarCambio(Terapista terapista) {
        if (terapista.getTelefono() != null && terapista.getTelefono().length() > 15) {
            throw new IllegalArgumentException("Teléfono: máximo 15 caracteres");
        }
        if (terapista.getActivo() == null) {
            throw new IllegalArgumentException("Falta el campo Activo");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            Long sId = idSecundario(req);
            if (id == null || sId == null || !dao.quitarServicio(id, sId)) {
                json.error(resp, 404, "Ese terapista no tiene ese servicio");
                return;
            }
            resp.setStatus(204);
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    /** /2/servicios/5 -> 5 */
    private Long idSecundario(HttpServletRequest req) {
        String[] partes = req.getPathInfo() == null ? new String[0] : req.getPathInfo().split("/");
        if (partes.length == 4 && partes[2].equals("servicios")) {
            try {
                return Long.valueOf(partes[3]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("El id debe ser un número");
            }
        }
        return null;
    }
}

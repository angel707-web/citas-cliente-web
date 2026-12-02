package pe.edu.senati.citas_cliente_web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.edu.senati.citas_cliente_web.comun.Json;
import pe.edu.senati.citas_cliente_web.dao.HibernateDao;

/**
 *   GET    /api/hibernate/estadisticas     cuántas consultas SQL y aciertos de caché hubo
 *   DELETE /api/hibernate/estadisticas     vuelve los contadores a cero
 *   GET    /api/hibernate/primer-nivel?id=1  dos find en la misma transacción
 */
@WebServlet("/api/hibernate/*")
public class HibernateServlet extends HttpServlet {

    private final HibernateDao dao;
    private final Json json;

    public HibernateServlet(HibernateDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        String ruta = req.getPathInfo();
        if ("/estadisticas".equals(ruta)) {
            json.enviar(resp, 200, dao.resumen());
        } else if ("/primer-nivel".equals(ruta)) {
            String id = req.getParameter("id");
            json.enviar(resp, 200, dao.primerNivel(id == null ? 1L : Long.valueOf(id)));
        } else {
            json.error(resp, 404, "Ruta no encontrada");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        dao.reiniciar();
        resp.setStatus(204);
    }
}

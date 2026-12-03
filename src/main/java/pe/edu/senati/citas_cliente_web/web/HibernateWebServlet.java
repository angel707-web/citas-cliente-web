package pe.edu.senati.citas_cliente_web.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.dao.HibernateDao;

/**
 * Reto de la clase 3: lo que Hibernate hace por dentro, en una página.
 *   GET  /web/hibernate     estadísticas, caché de primer y segundo nivel
 *   POST /web/hibernate     reinicia los contadores
 */
@WebServlet("/web/hibernate")
public class HibernateWebServlet extends HttpServlet {

    /** Clave del Map que devuelve HibernateDao, texto para la persona y qué significa. */
    private static final String[][] FILAS = {
        {"consultasSql", "Consultas SQL", "cada select, insert o update que fue a la base de datos"},
        {"entidadesCargadas", "Entidades cargadas", "objetos que Hibernate armó a partir de filas"},
        {"cache2Guardados", "Guardados en la caché", "entidades que entraron a la caché de segundo nivel"},
        {"cache2Aciertos", "Aciertos de caché", "veces que NO fue a la base porque ya lo tenía en la caché"},
        {"cache2Fallos", "Fallos de caché", "veces que lo buscó en la caché y no estaba"}
    };

    private final HibernateDao dao;

    public HibernateWebServlet(HibernateDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> datos = dao.resumen();
        StringBuilder html = new StringBuilder("<h2>Estadísticas (desde que arrancó o desde el último reinicio)</h2>");
        html.append("<table><tr><th>Contador</th><th>Valor</th><th>Qué significa</th></tr>");
        for (String[] fila : FILAS) {
            html.append("<tr><td>" + fila[1] + "</td><td><b>" + Html.esc(datos.get(fila[0])) + "</b></td><td>" + fila[2] + "</td></tr>");
        }
        html.append("</table>");
        html.append("<form method=\"post\" action=\"/web/hibernate\"><button class=\"peligro\">Reiniciar contadores</button></form>");

        html.append("<h2>Probar la caché de segundo nivel</h2><ol>"
                + "<li>Pulsa <b>Reiniciar contadores</b>.</li>"
                + "<li>Abre <a href=\"/web/servicios?id=1\" target=\"_blank\">servicio 1</a> y recárgala (F5).</li>"
                + "<li>Vuelve aquí y recarga: <b>Aciertos de caché</b> subió; en la consola hubo un solo select.</li></ol>");

        Map<String, Object> primer = dao.primerNivel(1L);
        html.append("<h2>Caché de primer nivel</h2>"
                + "<p>Dentro de una transacción se pide dos veces el mismo registro con <code>em.find</code>:</p>"
                + "<table><tr><th>¿Es el mismo objeto?</th><td>" + Html.esc(primer.get("mismoObjeto")) + "</td></tr>"
                + "<tr><th>Consultas SQL que hizo</th><td>" + Html.esc(primer.get("consultasSql")) + "</td></tr></table>"
                + "<p>0 consultas: lo sacó de la caché de segundo nivel. 1 consulta: la primera vez fue a la base y la segunda no.</p>");
        Html.enviar(req, resp, "Hibernate por dentro", html.toString());
    }

    /** El formulario solo sabe enviar POST: reinicia y vuelve a la página (POST-Redirect-GET). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        dao.reiniciar();
        resp.sendRedirect("/web/hibernate?ok");
    }
}

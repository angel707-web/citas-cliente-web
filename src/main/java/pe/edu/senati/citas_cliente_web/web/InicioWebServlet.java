package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.comun.Sesion;
import pe.edu.senati.citas_cliente_web.modelo.UsuarioSesion;

/** GET /web/inicio: menú del módulo, usuario de la sesión y datos de los listeners. */
@WebServlet("/web/inicio")
public class InicioWebServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesion = req.getSession(false);
        UsuarioSesion usuario = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(Sesion.USUARIO);

        String hola = usuario == null
                ? "<p>Todavía no iniciaste sesión. <a href=\"/web/login\">Iniciar sesión</a></p>"
                : "<p>Hola, <b>" + Html.esc(usuario.email()) + "</b> (rol " + Html.esc(usuario.rol()) + ").</p>";

        // Datos que guardaron los listeners en el ServletContext (compartido por todos los usuarios)
        Object inicio = getServletContext().getAttribute("inicio");
        AtomicInteger activas = (AtomicInteger) getServletContext().getAttribute("sesionesActivas");

        String html = hola
                + "<ul>"
                + "<li><a href=\"/web/servicios\">Servicios</a> (integrante 1)</li>"
                + "<li><a href=\"/web/terapistas\">Terapistas</a> (integrante 2)</li>"
                + "<li><a href=\"/web/clientes\">Clientes</a> (integrante 3)</li>"
                + "<li><a href=\"/web/citas\">Citas</a> (integrante 4)</li>"
                + "</ul>"
                + "<table><tr><th>La aplicación arrancó</th><td>" + Html.esc(inicio) + "</td></tr>"
                + "<tr><th>Sesiones activas</th><td>" + activas + "</td></tr></table>";

        Html.enviar(req, resp, "Módulo Cliente", html);
    }
}

package pe.edu.senati.citas_cliente_web.web;

import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.edu.senati.citas_cliente_web.comun.Html;
import pe.edu.senati.citas_cliente_web.comun.Sesion;
import pe.edu.senati.citas_cliente_web.dao.UsuarioDao;
import pe.edu.senati.citas_cliente_web.modelo.UsuarioLogin;
import pe.edu.senati.citas_cliente_web.modelo.UsuarioSesion;

/**
 * Login con página (la misma lógica que AuthServlet, pero con formulario y redirecciones):
 * GET  /web/login formulario
 * POST /web/login valida, guarda el usuario en la sesión y redirige a /web/inicio
 * GET  /web/salir cierra la sesión
 */
@WebServlet({"/web/login", "/web/salir"})
public class LoginWebServlet extends HttpServlet {

    private final UsuarioDao dao;

    public LoginWebServlet(UsuarioDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/web/salir".equals(req.getServletPath())) {
            HttpSession sesion = req.getSession(false);
            if (sesion != null) {
                sesion.invalidate(); // el SesionListener resta 1 a sesionesActivas
            }
            resp.sendRedirect("/web/login?salio");
            return;
        }
        String aviso = req.getParameter("salio") != null ? "<p class=\"ok\">Cerraste sesión.</p>" : "";
        Html.enviar(req, resp, "Iniciar sesión", aviso + formulario(""));
    }

    /** El formulario envía POST con email y password como parámetros (no JSON). */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = Html.param(req, "email");
        String password = req.getParameter("password");
        UsuarioLogin u = dao.buscarPorEmail(email == null ? "" : email)
                .filter(x -> x.password().equals(password)) // texto plano SOLO para aprender
                .orElse(null);
        if (u == null || !Boolean.TRUE.equals(u.activo())) {
            resp.setStatus(401);
            Html.enviar(req, resp, "Iniciar sesión",
                    Html.error("Correo o contraseña incorrectos, o usuario inactivo") + formulario(email));
            return;
        }
        HttpSession sesion = req.getSession(true); // crea la sesión y envía la cookie JSESSIONID
        sesion.setAttribute(Sesion.USUARIO, new UsuarioSesion(u.id(), u.email(), u.rol()));
        resp.sendRedirect("/web/inicio"); // POST-Redirect-GET
    }

    private String formulario(String email) {
        return "<form method=\"post\" action=\"/web/login\">"
                + "<label>Correo</label><input type=\"email\" name=\"email\" value=\"" + Html.esc(email) + "\">"
                + "<label>Contraseña</label><input type=\"password\" name=\"password\">"
                + "<br><button>Entrar</button></form>";
    }
}

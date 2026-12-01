package pe.edu.senati.citas_cliente_web.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Listener de la aplicación: se ejecuta UNA vez al arrancar y una vez al detener. */
@WebListener
public class InicioListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(InicioListener.class);

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        // El ServletContext es compartido por toda la aplicación: lo usan todos los servlets
        evento.getServletContext().setAttribute("inicio", LocalDateTime.now().toString());
        evento.getServletContext().setAttribute("sesionesActivas", new AtomicInteger(0));
        log.info("citas-cliente-web arrancó: el ServletContext está listo");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        log.info("citas-cliente-web se detiene");
    }
}

package pe.edu.senati.citas_cliente_web.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.concurrent.atomic.AtomicInteger;

/** Listener de sesiones: cuenta cuántas sesiones HTTP hay abiertas. */
@WebListener
public class SesionListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent evento) {
        contador(evento).incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) { // logout o 30 minutos sin uso
        contador(evento).decrementAndGet();
    }

    private AtomicInteger contador(HttpSessionEvent evento) {
        return (AtomicInteger) evento.getSession().getServletContext().getAttribute("sesionesActivas");
    }
}

package pe.edu.senati.citas_terapista_web.listener;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public class SesionListener implements HttpSessionListener {

    @Override
    public void sessionCreated(HttpSessionEvent evento) {
        AtomicInteger sesiones = contador(evento);
        if (sesiones != null) {
            sesiones.incrementAndGet();
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        AtomicInteger sesiones = contador(evento);
        if (sesiones != null) {
            sesiones.decrementAndGet();
        }
    }

    private AtomicInteger contador(HttpSessionEvent evento) {
        Object attr = evento.getSession().getServletContext().getAttribute("sesionesActivas");
        if (attr instanceof AtomicInteger atomicInteger) {
            return atomicInteger;
        }
        return null;
    }
}

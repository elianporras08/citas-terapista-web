package pe.edu.senati.citas_terapista_web.listener;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class InicioListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(InicioListener.class);

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        evento.getServletContext().setAttribute("inicio", LocalDateTime.now().toString());
        evento.getServletContext().setAttribute("sesionesActivas", new AtomicInteger(0));
        log.info("Aplicación citas-terapista-web iniciada");
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        log.info("Aplicación citas-terapista-web detenida");
    }
}

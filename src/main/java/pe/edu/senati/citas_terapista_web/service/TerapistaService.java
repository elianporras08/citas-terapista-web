package pe.edu.senati.citas_terapista_web.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import pe.edu.senati.citas_terapista_web.dao.TerapistaDao;
import pe.edu.senati.citas_terapista_web.modelo.Servicio;
import pe.edu.senati.citas_terapista_web.modelo.Terapista;

@Service
public class TerapistaService {

    private final TerapistaDao dao;

    public TerapistaService(TerapistaDao dao) {
        this.dao = dao;
    }

    public List<Terapista> listar(boolean activos) {
        return dao.listar(activos);
    }

    public Terapista buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el terapista " + id));
    }

    public List<Servicio> servicios(Long id) {
        buscar(id);
        return dao.servicios(id);
    }

    public void agregarServicio(Long id, Long servicioId) {
        // servicios es un Set: agregar uno que ya tiene no hace INSERT ni da error, por eso se revisa antes
        if (dao.servicios(id).stream().anyMatch(s -> s.getId().equals(servicioId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese terapista ya tiene ese servicio");
        }
        try {
            if (!dao.agregarServicio(id, servicioId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el terapista o el servicio");
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese terapista ya tiene ese servicio");
        }
    }

    public void quitarServicio(Long id, Long servicioId) {
        if (!dao.quitarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ese terapista no tiene ese servicio");
        }
    }
}
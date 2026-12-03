package pe.edu.senati.citas_terapista_web.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pe.edu.senati.citas_terapista_web.modelo.Servicio;
import pe.edu.senati.citas_terapista_web.modelo.Terapista;

@Repository
public class TerapistaDao {

    @PersistenceContext
    private EntityManager em;

    public List<Terapista> listar(boolean soloActivos) {
        String jpql = "SELECT t FROM Terapista t"
                + (soloActivos ? " WHERE t.activo = true" : "")
                + " ORDER BY t.apellidos, t.nombres";
        return em.createQuery(jpql, Terapista.class).getResultList();
    }

    public Optional<Terapista> buscar(Long id) {
        return Optional.ofNullable(em.find(Terapista.class, id));
    }

    @Transactional
    public boolean actualizar(Long id, Terapista x) {
        Terapista actual = em.find(Terapista.class, id);
        if (actual == null) {
            return false;
        }
        actual.setTelefono(x.getTelefono());
        actual.setActivo(x.getActivo());
        em.flush();
        return true;
    }

    @Transactional
    public void agregarServicio(Long terapistaId, Long servicioId) {
        Terapista terapista = em.find(Terapista.class, terapistaId);
        Servicio servicio = em.find(Servicio.class, servicioId);
        if (terapista != null && servicio != null) {
            terapista.getServicios().add(servicio);
            em.merge(terapista);
        }
    }

    @Transactional
    public void quitarServicio(Long terapistaId, Long servicioId) {
        Terapista terapista = em.find(Terapista.class, terapistaId);
        Servicio servicio = em.find(Servicio.class, servicioId);
        if (terapista != null && servicio != null) {
            terapista.getServicios().remove(servicio);
            em.merge(terapista);
        }
    }
}

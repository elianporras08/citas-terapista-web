package pe.edu.senati.citas_terapista_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pe.edu.senati.citas_terapista_web.modelo.Cita;

@Repository
public class CitaDao {

    @PersistenceContext
    private EntityManager em;

    public List<Cita> listar(LocalDate fecha) {
        return em.createQuery(
                "SELECT c FROM Cita c WHERE c.horaProgramada >= :inicio AND c.horaProgramada < :fin ORDER BY c.horaProgramada",
                Cita.class)
                .setParameter("inicio", fecha.atStartOfDay())
                .setParameter("fin", fecha.plusDays(1).atStartOfDay())
                .getResultList();
    }

    public Optional<Cita> buscar(Long id) {
        return Optional.ofNullable(em.find(Cita.class, id));
    }

    @Transactional
    public Cita crear(Cita x) {
        x.setId(null);
        x.setEstado("RESERVADA");
        x.setValoracion(null);
        em.persist(x);
        em.flush();
        return x;
    }

    @Transactional
    public void cambiarEstado(Long id, String valor) {
        Cita c = em.find(Cita.class, id);
        if (c != null) {
            c.setEstado(valor);
        }
    }
}

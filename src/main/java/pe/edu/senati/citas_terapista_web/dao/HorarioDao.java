package pe.edu.senati.citas_terapista_web.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pe.edu.senati.citas_terapista_web.modelo.Horario;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class HorarioDao {

    @PersistenceContext
    private EntityManager em; // el "administrador" de las entidades

    public List<Horario> listar(Long terapistaId) {
        if (terapistaId == null) {
            return em.createQuery("SELECT h FROM Horario h ORDER BY h.terapistaId, h.diaSemana, h.horaInicio", Horario.class)
                    .getResultList();
        }
        return em.createQuery("SELECT h FROM Horario h WHERE h.terapistaId = :terapistaId ORDER BY h.terapistaId, h.diaSemana, h.horaInicio", Horario.class)
                .setParameter("terapistaId", terapistaId)
                .getResultList();
    }

    public Optional<Horario> buscar(Long id) {
        return Optional.ofNullable(em.find(Horario.class, id)); // SELECT por id, sin escribirlo
    }

    @Transactional
    public Horario crear(Horario x) {
        x.setId(null);
        em.persist(x); // nueva -> administrada: JPA hará el INSERT
        em.flush();    // ejecuta el INSERT ahora (un dato repetido da error aquí)
        return x;      // ya tiene el id generado
    }

    @Transactional
    public boolean actualizar(Long id, Horario x) {
        Horario actual = em.find(Horario.class, id); // administrada
        if (actual == null) {
            return false;
        }
        actual.setTerapistaId(x.getTerapistaId());
        actual.setDiaSemana(x.getDiaSemana());
        actual.setHoraInicio(x.getHoraInicio());
        actual.setHoraFin(x.getHoraFin());
        em.flush(); // no escribimos UPDATE: JPA ve qué cambió (dirty checking)
        return true;
    }

    @Transactional
    public boolean borrar(Long id) {
        Horario actual = em.find(Horario.class, id);
        if (actual == null) {
            return false;
        }
        em.remove(actual); // administrada -> eliminada: DELETE al confirmar
        em.flush();
        return true;
    }
}
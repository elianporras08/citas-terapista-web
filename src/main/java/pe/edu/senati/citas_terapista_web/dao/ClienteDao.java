package pe.edu.senati.citas_terapista_web.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pe.edu.senati.citas_terapista_web.modelo.Cliente;

/** DAO: todo el acceso a datos de la tabla clientes está aquí y en ningún otro lugar. */
@Repository
public class ClienteDao {

    @PersistenceContext
    private EntityManager em;

    /** Todos, o los que empiezan con el texto: ?dni=... */
    public List<Cliente> listar(String dni) {
        if (dni == null || dni.isBlank()) {
            return em.createQuery(
                    "SELECT c FROM Cliente c ORDER BY c.apellidos, c.nombres",
                    Cliente.class)
                    .getResultList();
        }
        return em.createQuery(
                "SELECT c FROM Cliente c WHERE c.dni LIKE :dni ORDER BY c.apellidos, c.nombres",
                Cliente.class)
                .setParameter("dni", dni + "%")
                .getResultList();
    }

    public Optional<Cliente> buscar(Long id) {
        return Optional.ofNullable(em.find(Cliente.class, id));
    }

    /** Inserta un nuevo cliente y devuelve el registro con el id generado. */
    @Transactional
    public Cliente crear(Cliente x) {
        x.setId(null);
        em.persist(x);
        em.flush();
        return x;
    }
}

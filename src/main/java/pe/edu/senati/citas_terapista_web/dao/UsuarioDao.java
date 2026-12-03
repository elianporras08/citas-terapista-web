package pe.edu.senati.citas_terapista_web.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {
    @PersistenceContext
    private EntityManager em;

    public Optional<UsuarioLogin> buscarPorEmail(String email) {
        List<UsuarioLogin> resultados = em.createQuery("""
            SELECT new pe.edu.senati.citas_terapista_web.modelo.UsuarioLogin(u.id, u.email,
            u.password, u.activo, r.nombre)
            FROM Usuario u, Rol r
            WHERE r.id = u.rolId AND u.email = :email
            """, UsuarioLogin.class)
            .setParameter("email", email)
            .getResultList();

        return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
    }
}

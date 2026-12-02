package pe.edu.senati.citas_terapista_web.dao;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pe.edu.senati.citas_terapista_web.modelo.UsuarioLogin;

@Repository
public class UsuarioDao {

    @PersistenceContext
    private EntityManager em;

    /** JPQL con "SELECT new": arma un objeto UsuarioLogin con columnas de dos entidades. */
    public Optional<UsuarioLogin> buscarPorEmail(String email) {
        return em.createQuery("""
                SELECT new pe.edu.senati.citas_terapista_web.modelo.UsuarioLogin(
                    u.id, u.email, u.password, u.activo, r.nombre)
                FROM Usuario u JOIN Rol r ON r.id = u.rolId
                WHERE u.email = :email
                """, UsuarioLogin.class)
                .setParameter("email", email)
                .getResultList()   // lee todo de una vez (getResultStream fallaba sin transacción)
                .stream()
                .findFirst();
    }
}
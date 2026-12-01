package pe.edu.senati.citas_terapista_web.dao;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_terapista_web.modelo.Cita;

@Repository
public class CitaDao {

    private static final RowMapper<Cita> FILA = (rs, numFila) -> {
        Cita c = new Cita();
        c.setId(rs.getLong("id"));
        c.setClienteId(rs.getLong("cliente_id"));
        c.setTerapistaId(rs.getLong("terapista_id"));
        c.setServicioId(rs.getLong("servicio_id"));
        c.setHoraProgramada(rs.getObject("hora_programada", LocalDateTime.class));
        c.setEstado(rs.getString("estado"));
        c.setValoracion(rs.getObject("valoracion", Integer.class));
        return c;
    };

    private final JdbcTemplate jdbc;

    public CitaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Cita> listar(LocalDate fecha) {
        return jdbc.query(
                "SELECT * FROM citas WHERE hora_programada >= ? AND hora_programada < ? ORDER BY hora_programada",
                FILA,
                fecha.atStartOfDay(),
                fecha.plusDays(1).atStartOfDay()
        );
    }

    public Optional<Cita> buscar(Long id) {
        return jdbc.query("SELECT * FROM citas WHERE id = ?", FILA, id)
                .stream()
                .findFirst();
    }

    public Cita crear(Cita x) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO citas (cliente_id, terapista_id, servicio_id, hora_programada, estado, valoracion) VALUES (?, ?, ?, ?, 'RESERVADA', NULL)",
                    new String[]{"id"}
            );
            ps.setLong(1, x.getClienteId());
            ps.setLong(2, x.getTerapistaId());
            ps.setLong(3, x.getServicioId());
            ps.setObject(4, x.getHoraProgramada());
            return ps;
        }, clave);
        x.setId(clave.getKey().longValue());
        x.setEstado("RESERVADA");
        x.setValoracion(null);
        return x;
    }

    public void cambiarEstado(Long id, String valor) {
        jdbc.update("UPDATE citas SET estado = ? WHERE id = ?", valor, id);
    }
}

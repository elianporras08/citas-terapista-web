package pe.edu.senati.citas_terapista_web.dao;

import java.sql.PreparedStatement;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import pe.edu.senati.citas_terapista_web.modelo.Horario;

/** DAO: todo el SQL de la tabla horarios está aquí y en ningún otro lugar. */
@Repository
public class HorarioDao {

    private final JdbcTemplate jdbc;

    public HorarioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Cómo se convierte una fila del resultado en un objeto Horario. */
    private static final RowMapper<Horario> FILA = (rs, numFila) -> {
        Horario x = new Horario();
        x.setId(rs.getLong("id"));
        x.setTerapistaId(rs.getObject("terapista_id", Long.class));
        x.setDiaSemana(rs.getObject("dia_semana", Integer.class));
        x.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        x.setHoraFin(rs.getObject("hora_fin", LocalTime.class));
        return x;
    };

    /** Todos, o solo los de ?terapistaId=... */
    public List<Horario> listar(Long terapistaId) {
        if (terapistaId == null) {
            return jdbc.query("SELECT * FROM horarios ORDER BY terapista_id, dia_semana, hora_inicio", FILA);
        }
        return jdbc.query("SELECT * FROM horarios WHERE terapista_id = ? ORDER BY terapista_id, dia_semana, hora_inicio", FILA, terapistaId);
    }

    public Optional<Horario> buscar(Long id) {
        return jdbc.query("SELECT * FROM horarios WHERE id = ?", FILA, id).stream().findFirst();
    }

    /** INSERT con PreparedStatement y devuelve el registro con el id que generó la base. */
    public Horario crear(Horario x) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO horarios (terapista_id, dia_semana, hora_inicio, hora_fin) VALUES (?, ?, ?, ?)", new String[] {"id"});
            Object[] valores = {x.getTerapistaId(), x.getDiaSemana(), x.getHoraInicio(), x.getHoraFin()};
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]); // el ? número i + 1
            }
            return ps;
        }, clave);
        x.setId(clave.getKey().longValue());
        return x;
    }

    /** UPDATE: devuelve false si no existía ese id. */
    public boolean actualizar(Long id, Horario x) {
        return jdbc.update("UPDATE horarios SET terapista_id = ?, dia_semana = ?, hora_inicio = ?, hora_fin = ? WHERE id = ?",
            x.getTerapistaId(), x.getDiaSemana(), x.getHoraInicio(), x.getHoraFin(), id) == 1;
    }

    public boolean borrar(Long id) {
        return jdbc.update("DELETE FROM horarios WHERE id = ?", id) == 1;
    }
}
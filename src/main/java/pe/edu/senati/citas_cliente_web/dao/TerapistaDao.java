package pe.edu.senati.citas_cliente_web.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

/** DAO: todo el SQL de la tabla terapistas está aquí y en ningún otro lugar. */
@Repository
public class TerapistaDao {

    private final JdbcTemplate jdbc;

    public TerapistaDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Cómo se convierte una fila del resultado en un objeto Terapista. */
    private static final RowMapper<Terapista> FILA = (rs, numFila) -> {
        Terapista x = new Terapista();
        x.setId(rs.getLong("id"));
        x.setNombres(rs.getObject("nombres", String.class));
        x.setApellidos(rs.getObject("apellidos", String.class));
        x.setDni(rs.getObject("dni", String.class));
        x.setTelefono(rs.getObject("telefono", String.class));
        x.setActivo(rs.getObject("activo", Boolean.class));
        return x;
    };

    public List<Terapista> listar(boolean soloActivos) {
        String sql = "SELECT * FROM terapistas" + (soloActivos ? " WHERE activo = TRUE" : "") + " ORDER BY apellidos, nombres";
        return jdbc.query(sql, FILA);
    }

    public Optional<Terapista> buscar(Long id) {
        return jdbc.query("SELECT * FROM terapistas WHERE id = ?", FILA, id).stream().findFirst();
    }

    /** UPDATE: devuelve false si no existía ese id. */
    public boolean actualizar(Long id, Terapista x) {
        return jdbc.update("UPDATE terapistas SET telefono = ?, activo = ? WHERE id = ?", x.getTelefono(), x.getActivo(), id) == 1;
    }
}

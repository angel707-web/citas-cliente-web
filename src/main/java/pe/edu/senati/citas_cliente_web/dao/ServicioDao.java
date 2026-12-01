package pe.edu.senati.citas_cliente_web.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/** DAO: todo el SQL de la tabla servicios está aquí y en ningún otro lugar. */
@Repository
public class ServicioDao {

    private final JdbcTemplate jdbc;

    public ServicioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Cómo se convierte una fila del resultado en un objeto Servicio. */
    private static final RowMapper<Servicio> FILA = (rs, numFila) -> {
        Servicio x = new Servicio();
        x.setId(rs.getLong("id"));
        x.setTitulo(rs.getObject("titulo", String.class));
        x.setDescripcion(rs.getObject("descripcion", String.class));
        x.setCosto(rs.getObject("costo", BigDecimal.class));
        x.setDuracion(rs.getObject("duracion", Integer.class));
        x.setFoto(rs.getObject("foto", String.class));
        x.setActivo(rs.getObject("activo", Boolean.class));
        return x;
    };

    public List<Servicio> listar() {
        return jdbc.query("SELECT * FROM servicios WHERE activo = TRUE ORDER BY titulo", FILA);
    }

    public Optional<Servicio> buscar(Long id) {
        return jdbc.query("SELECT * FROM servicios WHERE id = ?", FILA, id).stream().findFirst();
    }

    /** INSERT con PreparedStatement y devuelve el registro con el id que generó la base. */
    public Servicio crear(Servicio x) {
        KeyHolder clave = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO servicios (titulo, descripcion, costo, duracion, foto, activo) VALUES (?, ?, ?, ?, ?, TRUE)", new String[] {"id"});
            Object[] valores = {x.getTitulo(), x.getDescripcion(), x.getCosto(), x.getDuracion(), x.getFoto()};
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);  // el ? número i + 1
            }
            return ps;
        }, clave);
        x.setId(clave.getKey().longValue());
        x.setActivo(true);
        return x;
    }

    /** UPDATE: devuelve false si no existía ese id. */
    public boolean actualizar(Long id, Servicio x) {
        return jdbc.update("UPDATE servicios SET titulo = ?, descripcion = ?, costo = ?, duracion = ?, foto = ? WHERE id = ?", x.getTitulo(), x.getDescripcion(), x.getCosto(), x.getDuracion(), x.getFoto(), id) == 1;
    }

    /** No se borra: se desactiva (los registros antiguos lo siguen usando). */
    public boolean borrar(Long id) {
        return jdbc.update("UPDATE servicios SET activo = FALSE WHERE id = ?", id) == 1;
    }
}

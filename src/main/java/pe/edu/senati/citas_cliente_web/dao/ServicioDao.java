package pe.edu.senati.citas_cliente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class ServicioDao {

    @PersistenceContext
    private EntityManager em;  // el "administrador" de las entidades

    public List<Servicio> listar() {
        // JPQL: se consulta la CLASE Servicio y sus atributos, no la tabla
        return em.createQuery("SELECT s FROM Servicio s WHERE s.activo = true ORDER BY s.titulo", Servicio.class).getResultList();
    }

    public Optional<Servicio> buscar(Long id) {
        return Optional.ofNullable(em.find(Servicio.class, id));  // SELECT por id, sin escribirlo
    }

    @Transactional
    public Servicio crear(Servicio x) {
        x.setId(null);
        x.setActivo(true);
        em.persist(x);  // nueva -> administrada: JPA hará el INSERT
        em.flush();     // ejecuta el INSERT ahora (un dato repetido da error aquí)
        return x;       // ya tiene el id generado
    }

    @Transactional
    public boolean actualizar(Long id, Servicio x) {
        Servicio actual = em.find(Servicio.class, id);  // administrada
        if (actual == null) {
            return false;
        }
        actual.setTitulo(x.getTitulo());
        actual.setDescripcion(x.getDescripcion());
        actual.setCosto(x.getCosto());
        actual.setDuracion(x.getDuracion());
        actual.setFoto(x.getFoto());
        em.flush();     // no escribimos UPDATE: JPA ve qué cambió (dirty checking)
        return true;
    }

    @Transactional
    public boolean borrar(Long id) {
        Servicio actual = em.find(Servicio.class, id);
        if (actual == null) {
            return false;
        }
        actual.setActivo(false);  // al terminar la transacción JPA hace el UPDATE
        return true;
    }
}

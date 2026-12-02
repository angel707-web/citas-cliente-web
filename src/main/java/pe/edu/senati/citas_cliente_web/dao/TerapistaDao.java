package pe.edu.senati.citas_cliente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class TerapistaDao {

    @PersistenceContext
    private EntityManager em;  // el "administrador" de las entidades

    public List<Terapista> listar(boolean soloActivos) {
        String jpql = "SELECT t FROM Terapista t" + (soloActivos ? " WHERE t.activo = true" : "") + " ORDER BY t.apellidos, t.nombres";
        return em.createQuery(jpql, Terapista.class).getResultList();
    }

    public Optional<Terapista> buscar(Long id) {
        return Optional.ofNullable(em.find(Terapista.class, id));  // SELECT por id, sin escribirlo
    }

    @Transactional
    public boolean actualizar(Long id, Terapista x) {
        Terapista actual = em.find(Terapista.class, id);  // administrada
        if (actual == null) {
            return false;
        }
        actual.setTelefono(x.getTelefono());
        actual.setActivo(x.getActivo());
        em.flush();     // no escribimos UPDATE: JPA ve qué cambió (dirty checking)
        return true;
    }

    /** HQL navegando la relación: ya no se menciona la tabla intermedia. */
    public List<Servicio> servicios(Long id) {
        return em.createQuery("select s from Terapista t join t.servicios s where t.id = :id order by s.id", Servicio.class)
                .setParameter("id", id)
                .getResultList();
    }

    /** Agregar a la colección = INSERT en terapista_servicios (lo escribe Hibernate). */
    @Transactional
    public boolean agregarServicio(Long id, Long sId) {
        Terapista t = em.find(Terapista.class, id);
        Servicio s = em.find(Servicio.class, sId);
        if (t == null || s == null) {
            return false;
        }
        t.getServicios().add(s);
        return true;
    }

    /** Quitar de la colección = DELETE en terapista_servicios. */
    @Transactional
    public boolean quitarServicio(Long id, Long sId) {
        Terapista t = em.find(Terapista.class, id);
        if (t == null) {
            return false;
        }
        return t.getServicios().removeIf(s -> s.getId().equals(sId));
    }
}

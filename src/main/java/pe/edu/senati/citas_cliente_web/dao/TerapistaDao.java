package pe.edu.senati.citas_cliente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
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
}

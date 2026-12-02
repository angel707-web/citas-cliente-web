package pe.edu.senati.citas_cliente_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.modelo.Cita;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class CitaDao {

    @PersistenceContext
    private EntityManager em;  // el "administrador" de las entidades

    public List<Cita> listar(LocalDate fecha) {
        return em.createQuery("SELECT c FROM Cita c WHERE c.horaProgramada >= :desde AND c.horaProgramada < :hasta ORDER BY c.horaProgramada", Cita.class)
                .setParameter("desde", fecha.atStartOfDay())
                .setParameter("hasta", fecha.plusDays(1).atStartOfDay())
                .getResultList();
    }

    public Optional<Cita> buscar(Long id) {
        return Optional.ofNullable(em.find(Cita.class, id));  // SELECT por id, sin escribirlo
    }

    @Transactional
    public Cita crear(Cita x) {
        x.setId(null);
        x.setEstado("RESERVADA");
        x.setValoracion(null);
        em.persist(x);  // nueva -> administrada: JPA hará el INSERT
        em.flush();     // ejecuta el INSERT ahora (un dato repetido da error aquí)
        return x;       // ya tiene el id generado
    }

    @Transactional
    public void cambiarEstado(Long id, String valor) {
        Cita actual = em.find(Cita.class, id);
        if (actual != null) {
            actual.setEstado(valor);  // dirty checking
        }
    }
}

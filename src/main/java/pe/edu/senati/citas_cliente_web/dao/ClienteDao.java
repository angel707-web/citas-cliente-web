package pe.edu.senati.citas_cliente_web.dao;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.modelo.Cliente;

/** El mismo DAO de la clase 1, con los mismos métodos. Por dentro: EntityManager y JPQL en lugar de SQL. */
@Repository
public class ClienteDao {

    @PersistenceContext
    private EntityManager em;  // el "administrador" de las entidades

    public List<Cliente> listar(String dni) {
        if (dni == null || dni.isBlank()) {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.apellidos, c.nombres", Cliente.class).getResultList();
        }
        return em.createQuery("SELECT c FROM Cliente c WHERE c.dni LIKE :dni ORDER BY c.apellidos, c.nombres", Cliente.class)
                .setParameter("dni", dni + "%")  // parámetro con nombre: evita la inyección SQL
                .getResultList();
    }

    public Optional<Cliente> buscar(Long id) {
        return Optional.ofNullable(em.find(Cliente.class, id));  // SELECT por id, sin escribirlo
    }

    @Transactional
    public Cliente crear(Cliente x) {
        x.setId(null);
        em.persist(x);  // nueva -> administrada: JPA hará el INSERT
        em.flush();     // ejecuta el INSERT ahora (un dato repetido da error aquí)
        return x;       // ya tiene el id generado
    }
}

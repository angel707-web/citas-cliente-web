package pe.edu.senati.citas_cliente_web.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_cliente_web.dto.ResumenDTO;
import pe.edu.senati.citas_cliente_web.modelo.Antecedente;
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

    /** join fetch: trae el cliente y sus antecedentes en UNA sola consulta. */
    @Transactional(readOnly = true)
    public List<AntecedenteDTO> antecedentes(Long id) {
        return em.createQuery("select distinct p from Cliente p left join fetch p.antecedentes where p.id = :id", Cliente.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .map(p -> p.getAntecedentes().stream()
                        .map(a -> new AntecedenteDTO(a.getId(), a.getFecha(), a.getDescripcion()))
                        .toList())
                .orElse(List.of());
    }

    /** cascade = ALL: no se llama a em.persist(hijo); se guarda al guardar el cliente. */
    @Transactional
    public Optional<AntecedenteDTO> agregarAntecedente(Long id, AntecedenteDTO datos) {
        Cliente p = em.find(Cliente.class, id);
        if (p == null) {
            return Optional.empty();
        }
        Antecedente a = new Antecedente();
        a.setDescripcion(datos.descripcion());
        a.setFecha(datos.fecha() == null ? LocalDate.now() : datos.fecha());
        p.agregarAntecedente(a);
        em.flush();  // aquí Hibernate hace el INSERT en antecedentes
        return Optional.of(new AntecedenteDTO(a.getId(), a.getFecha(), a.getDescripcion()));
    }

    /**
     * Resumen: cada cliente con cuántos antecedentes tiene.
     * MAL (N+1): listar y llamar p.getAntecedentes().size() en un for = 1 consulta + 1 por cliente.
     * BIEN: una sola consulta HQL con join y count.
     */
    public List<ResumenDTO> resumen() {
        return em.createQuery("""
                select new pe.edu.senati.citas_cliente_web.dto.ResumenDTO(p.id, concat(p.nombres, ' ', p.apellidos), count(a))
                from Cliente p left join p.antecedentes a
                group by p.id, p.nombres, p.apellidos
                order by p.apellidos
                """, ResumenDTO.class)
                .getResultList();
    }
}

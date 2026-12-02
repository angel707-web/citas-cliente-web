package pe.edu.senati.citas_cliente_web.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/** Lo propio de Hibernate (fuera del estándar JPA): se obtiene con unwrap. */
@Repository
public class HibernateDao {

    @PersistenceContext
    private EntityManager em;

    private Statistics estadisticas() {
        // JPA es la interfaz; Hibernate es quien la implementa. unwrap nos da el objeto de Hibernate.
        return em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
    }

    public Map<String, Object> resumen() {
        Statistics st = estadisticas();
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("consultasSql", st.getPrepareStatementCount());
        datos.put("entidadesCargadas", st.getEntityLoadCount());
        datos.put("cache2Aciertos", st.getSecondLevelCacheHitCount());
        datos.put("cache2Fallos", st.getSecondLevelCacheMissCount());
        datos.put("cache2Guardados", st.getSecondLevelCachePutCount());
        return datos;
    }

    public void reiniciar() {
        estadisticas().clear();
    }

    /** Caché de PRIMER nivel: dentro de una transacción, el segundo find no va a la base. */
    @Transactional(readOnly = true)
    public Map<String, Object> primerNivel(Long id) {
        long antes = estadisticas().getPrepareStatementCount();
        Servicio a = em.find(Servicio.class, id);
        Servicio b = em.find(Servicio.class, id);
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("mismoObjeto", a == b);
        datos.put("consultasSql", estadisticas().getPrepareStatementCount() - antes);
        return datos;
    }
}

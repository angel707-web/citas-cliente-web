package pe.edu.senati.citas_cliente_web.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.senati.citas_cliente_web.dto.CitaDTO;
import pe.edu.senati.citas_cliente_web.dto.CitaNuevaDTO;
import pe.edu.senati.citas_cliente_web.dto.ReporteDTO;
import pe.edu.senati.citas_cliente_web.modelo.Cita;
import pe.edu.senati.citas_cliente_web.modelo.Cliente;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

@Repository
public class CitaDao {

    @PersistenceContext
    private EntityManager em;

    /** HQL con join fetch: UNA consulta trae citas y sus relaciones (sin N+1). */
    @Transactional(readOnly = true)
    public List<CitaDTO> listar(LocalDate fecha) {
        return em.createQuery("""
                select c from Cita c join fetch c.cliente join fetch c.terapista join fetch c.servicio
                where c.horaProgramada >= :desde and c.horaProgramada < :hasta
                order by c.horaProgramada
                """, Cita.class)
                .setParameter("desde", fecha.atStartOfDay())
                .setParameter("hasta", fecha.plusDays(1).atStartOfDay())
                .getResultStream()
                .map(CitaDTO::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<CitaDTO> buscar(Long id) {
        // dentro de la transacción, las relaciones LAZY se cargan sin error
        return Optional.ofNullable(em.find(Cita.class, id)).map(CitaDTO::de);
    }

    @Transactional
    public CitaDTO crear(CitaNuevaDTO datos) {
        Cliente cliente = datos.clienteId() == null ? null : em.find(Cliente.class, datos.clienteId());
        Terapista terapista = datos.terapistaId() == null ? null : em.find(Terapista.class, datos.terapistaId());
        Servicio servicio = datos.servicioId() == null ? null : em.find(Servicio.class, datos.servicioId());
        if (cliente == null || terapista == null || servicio == null) {
            throw new CitaRechazadaException(400, "No existe: revisa cliente, terapista o servicio");
        }
        Cita x = new Cita();
        x.setCliente(cliente);
        x.setTerapista(terapista);
        x.setServicio(servicio);
        x.setHoraProgramada(datos.horaProgramada());
        x.setEstado("RESERVADA");
        x.setValoracion(null);
        em.persist(x);
        em.flush(); // un dato repetido falla aquí -> 409
        return CitaDTO.de(x);
    }

    @Transactional
    public void cambiarEstado(Long id, String valor) {
        Cita x = em.find(Cita.class, id);
        if (x != null) {
            x.setEstado(valor);
        }
    }

    /** SQL NATIVO: citas atendidas e ingresos por servicio. Se escribe SQL de la base (tablas y columnas). */
    @SuppressWarnings("unchecked")
    public List<ReporteDTO> reporte() {
        List<Object[]> filas = em.createNativeQuery("""
                SELECT s.titulo, COUNT(*), SUM(s.costo) FROM citas c JOIN servicios s ON s.id = c.servicio_id
                WHERE c.estado = 'ATENDIDA' GROUP BY s.titulo ORDER BY 3 DESC
                """).getResultList();
        return filas.stream()
                .map(f -> new ReporteDTO(
                        (String) f[0],
                        ((Number) f[1]).longValue(),
                        f.length > 2 && f[2] != null ? new BigDecimal(f[2].toString()) : null))
                .toList();
    }
}

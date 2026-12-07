package pe.edu.senati.citas_cliente_web.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_cliente_web.dao.CitaDao;
import pe.edu.senati.citas_cliente_web.dao.CitaRechazadaException;
import pe.edu.senati.citas_cliente_web.dto.CitaDTO;
import pe.edu.senati.citas_cliente_web.dto.CitaNuevaDTO;
import pe.edu.senati.citas_cliente_web.dto.ReporteDTO;

/** Reglas de negocio de citas (compartidas entre páginas y API). */
@Service
public class CitaService {

    private final CitaDao dao;

    public CitaService(CitaDao dao) {
        this.dao = dao;
    }

    public List<CitaDTO> listar(LocalDate fecha) {
        return dao.listar(fecha);
    }

    public CitaDTO buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la cita " + id));
    }

    public CitaDTO crear(CitaNuevaDTO datos) {
        try {
            return dao.crear(datos);
        } catch (CitaRechazadaException e) {
            throw new ResponseStatusException(HttpStatus.valueOf(e.getEstado()), e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El terapista ya tiene una cita a esa hora");
        }
    }

    public CitaDTO cancelar(Long id) {
        CitaDTO actual = buscar(id);
        if (!"RESERVADA".equals(actual.estado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Solo se puede cancelar si está RESERVADA; está " + actual.estado());
        }
        dao.cambiarEstado(id, "CANCELADA");
        return buscar(id);
    }

    public List<ReporteDTO> reporte() {
        return dao.reporte();
    }
}

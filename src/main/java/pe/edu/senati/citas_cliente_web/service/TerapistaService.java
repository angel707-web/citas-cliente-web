package pe.edu.senati.citas_cliente_web.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_cliente_web.dao.TerapistaDao;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;
import pe.edu.senati.citas_cliente_web.modelo.Terapista;

/** Reglas de negocio de terapistas. */
@Service
public class TerapistaService {

    private final TerapistaDao dao;

    public TerapistaService(TerapistaDao dao) {
        this.dao = dao;
    }

    public List<Terapista> listar(boolean soloActivos) {
        return dao.listar(soloActivos);
    }

    public Terapista buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el terapista " + id));
    }

    public List<Servicio> servicios(Long id) {
        buscar(id);
        return dao.servicios(id);
    }

    public void agregarServicio(Long id, Long servicioId) {
        boolean yaTiene = dao.servicios(id).stream().anyMatch(s -> s.getId().equals(servicioId));
        if (yaTiene) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El terapista ya atiende ese servicio");
        }
        try {
            if (!dao.agregarServicio(id, servicioId)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el terapista o el servicio");
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El terapista ya atiende ese servicio");
        }
    }

    public void quitarServicio(Long id, Long servicioId) {
        if (!dao.quitarServicio(id, servicioId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró ese servicio en el terapista");
        }
    }
}

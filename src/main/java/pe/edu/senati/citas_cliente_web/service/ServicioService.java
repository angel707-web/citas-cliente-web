package pe.edu.senati.citas_cliente_web.service;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_cliente_web.dao.ServicioDao;
import pe.edu.senati.citas_cliente_web.modelo.Servicio;

/** Reglas de negocio de servicios. */
@Service
public class ServicioService {

    private final ServicioDao dao;

    public ServicioService(ServicioDao dao) {
        this.dao = dao;
    }

    public List<Servicio> listar() {
        return dao.listar();
    }

    public Servicio buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el servicio " + id));
    }

    public Servicio crear(Servicio x) {
        try {
            return dao.crear(x);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un servicio con ese título");
        }
    }

    public void actualizar(Long id, Servicio x) {
        try {
            if (!dao.actualizar(id, x)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el servicio " + id);
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un servicio con ese título");
        }
    }

    public void borrar(Long id) {
        if (!dao.borrar(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el servicio " + id);
        }
    }
}

package pe.edu.senati.citas_cliente_web.service;

import java.util.List;
import org.springframework.stereotype.Service;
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
}

package pe.edu.senati.citas_cliente_web.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.senati.citas_cliente_web.dao.ClienteDao;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteForm;
import pe.edu.senati.citas_cliente_web.dto.ResumenDTO;
import pe.edu.senati.citas_cliente_web.modelo.Cliente;

/** Reglas de negocio de clientes para controladores web y API. */
@Service
public class ClienteService {

    private final ClienteDao dao;

    public ClienteService(ClienteDao dao) {
        this.dao = dao;
    }

    public List<Cliente> listar(String dni) {
        return dao.listar(dni);
    }

    public Cliente buscar(Long id) {
        return dao.buscar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese cliente"));
    }

    public List<AntecedenteDTO> antecedentes(Long id) {
        return dao.antecedentes(id);
    }

    public AntecedenteDTO agregarAntecedente(Long id, AntecedenteForm form) {
        AntecedenteDTO dto = new AntecedenteDTO(null, form.getFecha(), form.getDescripcion().trim());
        return dao.agregarAntecedente(id, dto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ese cliente"));
    }

    public List<ResumenDTO> resumen() {
        return dao.resumen();
    }
}

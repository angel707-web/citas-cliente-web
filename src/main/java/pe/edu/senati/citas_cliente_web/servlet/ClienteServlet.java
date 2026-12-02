package pe.edu.senati.citas_cliente_web.servlet;

import java.time.LocalDate;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import pe.edu.senati.citas_cliente_web.comun.Json;
import pe.edu.senati.citas_cliente_web.dao.ClienteDao;
import pe.edu.senati.citas_cliente_web.dto.AntecedenteDTO;
import pe.edu.senati.citas_cliente_web.modelo.Cliente;

/**
 * Servlet de clientes:
 *   GET  /api/clientes?dni=...
 *   GET  /api/clientes/{id}
 *   POST /api/clientes
 *   GET  /api/clientes/resumen           NUEVO
 *   GET  /api/clientes/{id}/antecedentes NUEVO
 *   POST /api/clientes/{id}/antecedentes NUEVO
 */
@WebServlet("/api/clientes/*")
public class ClienteServlet extends HttpServlet {

    private final ClienteDao dao;
    private final Json json;

    public ClienteServlet(ClienteDao dao, Json json) {
        this.dao = dao;
        this.json = json;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) {
        try {
            if ("/resumen".equals(req.getPathInfo())) {
                json.enviar(resp, 200, dao.resumen());
                return;
            }
            Long id = json.idDeRuta(req);
            if (id == null) {
                String filtro = req.getParameter("dni");
                json.enviar(resp, 200, dao.listar(filtro));
                return;
            }
            if ("antecedentes".equals(json.subruta(req))) {
                if (dao.buscar(id).isEmpty()) {
                    json.error(resp, 404, "No existe el cliente " + id);
                } else {
                    json.enviar(resp, 200, dao.antecedentes(id));
                }
                return;
            }
            dao.buscar(id).ifPresentOrElse(
                    cliente -> json.enviar(resp, 200, cliente),
                    () -> json.error(resp, 404, "No existe el cliente " + id));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) {
        try {
            Long id = json.idDeRuta(req);
            if (id != null && "antecedentes".equals(json.subruta(req))) {
                AntecedenteDTO datos = json.leer(req, AntecedenteDTO.class);
                validarAntecedente(datos);
                dao.agregarAntecedente(id, datos).ifPresentOrElse(
                        a -> json.enviar(resp, 201, a),
                        () -> json.error(resp, 404, "No existe el cliente " + id));
                return;
            }
            Cliente cliente = json.leer(req, Cliente.class);
            validar(cliente);
            json.enviar(resp, 201, dao.crear(cliente));
        } catch (IllegalArgumentException e) {
            json.error(resp, 400, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            json.error(resp, 409, "Ya existe un cliente con ese DNI");
        }
    }

    /** Con Servlets las validaciones se escriben a mano. */
    private void validar(Cliente cliente) {
        if (cliente.getNombres() == null || cliente.getNombres().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Nombres");
        }
        if (cliente.getNombres() != null && cliente.getNombres().length() > 60) {
            throw new IllegalArgumentException("Nombres: máximo 60 caracteres");
        }
        if (cliente.getApellidos() == null || cliente.getApellidos().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Apellidos");
        }
        if (cliente.getApellidos() != null && cliente.getApellidos().length() > 60) {
            throw new IllegalArgumentException("Apellidos: máximo 60 caracteres");
        }
        if (cliente.getDni() == null || cliente.getDni().isBlank()) {
            throw new IllegalArgumentException("Falta el campo DNI");
        }
        if (cliente.getDni() != null && !cliente.getDni().matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener 8 dígitos");
        }
        if (cliente.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("Falta el campo Fecha de nacimiento");
        }
        if (cliente.getFechaNacimiento() != null && !cliente.getFechaNacimiento().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha de nacimiento: debe ser una fecha pasada");
        }
        if (cliente.getTelefono() != null && cliente.getTelefono().length() > 15) {
            throw new IllegalArgumentException("Teléfono: máximo 15 caracteres");
        }
        if (cliente.getCorreo() != null && cliente.getCorreo().length() > 100) {
            throw new IllegalArgumentException("Correo: máximo 100 caracteres");
        }
        if (cliente.getCorreo() != null && !cliente.getCorreo().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Correo: no es un correo válido");
        }
    }

    private void validarAntecedente(AntecedenteDTO datos) {
        if (datos.fecha() != null && datos.fecha().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Fecha (vacía = hoy): no puede ser futura");
        }
        if (datos.descripcion() == null || datos.descripcion().isBlank()) {
            throw new IllegalArgumentException("Falta el campo Descripción");
        }
        if (datos.descripcion() != null && datos.descripcion().length() > 2000) {
            throw new IllegalArgumentException("Descripción: máximo 2000 caracteres");
        }
    }
}

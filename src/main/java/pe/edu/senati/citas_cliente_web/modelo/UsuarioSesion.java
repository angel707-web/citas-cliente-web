package pe.edu.senati.citas_cliente_web.modelo;

import java.io.Serializable;

public record UsuarioSesion(Long id, String email, String rol) implements Serializable {
}
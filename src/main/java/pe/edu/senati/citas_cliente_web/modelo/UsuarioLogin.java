package pe.edu.senati.citas_cliente_web.modelo;

public record UsuarioLogin(Long id, String email, String password, Boolean activo, String rol) {
}
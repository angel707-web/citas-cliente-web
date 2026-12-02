package pe.edu.senati.citas_cliente_web.dao;

/**
 * Regla que impide guardar. Es una excepción propia porque Spring convierte las
 * IllegalArgumentException que salen de un @Repository en otra excepción
 * (InvalidDataAccessApiUsageException).
 */
public class CitaRechazadaException extends RuntimeException {

    private final int estado; // código HTTP: 400 o 409

    public CitaRechazadaException(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public int getEstado() {
        return estado;
    }
}

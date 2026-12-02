package pe.edu.senati.citas_cliente_web.dto;

import java.time.LocalDateTime;
import pe.edu.senati.citas_cliente_web.modelo.Cita;

/** Cita como se envía en el JSON: con nombres, sin las entidades completas. */
public record CitaDTO(Long id, LocalDateTime horaProgramada, String estado, Integer valoracion, String cliente, String terapista, String servicio) {

    public static CitaDTO de(Cita x) {
        return new CitaDTO(
                x.getId(),
                x.getHoraProgramada(),
                x.getEstado(),
                x.getValoracion(),
                x.getCliente().getNombres() + " " + x.getCliente().getApellidos(),
                x.getTerapista().getNombres() + " " + x.getTerapista().getApellidos(),
                x.getServicio().getTitulo());
    }
}

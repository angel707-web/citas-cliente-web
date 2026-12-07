package pe.edu.senati.citas_cliente_web.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

/** Formulario web para crear una cita con Thymeleaf + Bean Validation. */
public class CitaForm {

    @NotNull(message = "Elige un cliente")
    private Long clienteId;

    @NotNull(message = "Elige un terapista")
    private Long terapistaId;

    @NotNull(message = "Elige un servicio")
    private Long servicioId;

    @NotNull(message = "Indica la fecha y hora")
    @Future(message = "Debe ser en el futuro")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime horaProgramada;

    public CitaNuevaDTO aDTO() {
        return new CitaNuevaDTO(clienteId, terapistaId, servicioId, horaProgramada);
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getTerapistaId() {
        return terapistaId;
    }

    public void setTerapistaId(Long terapistaId) {
        this.terapistaId = terapistaId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public LocalDateTime getHoraProgramada() {
        return horaProgramada;
    }

    public void setHoraProgramada(LocalDateTime horaProgramada) {
        this.horaProgramada = horaProgramada;
    }
}

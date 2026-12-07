package pe.edu.senati.citas_terapista_web.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

/** Formulario para crear una cita desde Thymeleaf. */
public class CitaForm {

    @NotNull(message = "Falta el campo Cliente")
    private Long clienteId;

    @NotNull(message = "Falta el campo Terapista")
    private Long terapistaId;

    @NotNull(message = "Falta el campo Servicio")
    private Long servicioId;

    @NotNull(message = "Falta el campo Fecha y hora")
    @Future(message = "Fecha y hora: debe ser en el futuro")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime horaProgramada;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getTerapistaId() { return terapistaId; }
    public void setTerapistaId(Long terapistaId) { this.terapistaId = terapistaId; }
    public Long getServicioId() { return servicioId; }
    public void setServicioId(Long servicioId) { this.servicioId = servicioId; }
    public LocalDateTime getHoraProgramada() { return horaProgramada; }
    public void setHoraProgramada(LocalDateTime horaProgramada) { this.horaProgramada = horaProgramada; }

    public CitaNuevaDTO aDTO() {
        return new CitaNuevaDTO(clienteId, terapistaId, servicioId, horaProgramada);
    }
}

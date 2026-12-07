package pe.edu.senati.citas_terapista_web.dto;

import java.time.LocalDateTime;

/** Lo que llega en el POST /api/citas (la entidad ya no tiene los ids sueltos). */
public record CitaNuevaDTO(Long clienteId, Long terapistaId, Long servicioId, LocalDateTime horaProgramada) {
}

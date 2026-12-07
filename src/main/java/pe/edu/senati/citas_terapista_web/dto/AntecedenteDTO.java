package pe.edu.senati.citas_terapista_web.dto;

import java.time.LocalDate;

/** Lo que se envía en el JSON: sin el objeto Cliente (evita el ciclo cliente -> antecedente -> cliente...). */
public record AntecedenteDTO(Long id, LocalDate fecha, String descripcion) {
}

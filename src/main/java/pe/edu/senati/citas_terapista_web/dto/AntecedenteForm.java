package pe.edu.senati.citas_terapista_web.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

/** Formulario para agregar un antecedente desde Thymeleaf. */
public class AntecedenteForm {

    @PastOrPresent(message = "Fecha (vacía = hoy): no puede ser futura")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @NotBlank(message = "Falta el campo Descripción")
    @Size(max = 2000, message = "Descripción: máximo 2000 caracteres")
    private String descripcion;

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public AntecedenteDTO aDTO() {
        return new AntecedenteDTO(null, fecha, descripcion);
    }
}

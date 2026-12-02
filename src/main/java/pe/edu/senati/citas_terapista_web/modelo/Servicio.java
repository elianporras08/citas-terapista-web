package pe.edu.senati.citas_terapista_web.modelo;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidad de APOYO (solo lectura): este módulo no la administra, pero la necesita para sus relaciones. */
@Entity
@Table(name = "servicios")
public class Servicio {

    @Id
    private Long id;

    private String titulo;

    private BigDecimal costo;

    private Integer duracion;

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public BigDecimal getCosto() { return costo; }
    public Integer getDuracion() { return duracion; }
}
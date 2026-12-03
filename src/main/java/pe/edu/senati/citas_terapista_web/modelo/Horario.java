package pe.edu.senati.citas_terapista_web.modelo;

import java.time.LocalTime;

import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/** Entidad JPA. Desde la clase 3 se guarda en la caché de segundo nivel: se lee mucho y cambia poco. */
@Entity
@Table(name = "horarios")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // el id lo genera la base (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false)
    private Long terapistaId;

    @Column(nullable = false)
    private Integer diaSemana;

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTerapistaId() { return terapistaId; }
    public void setTerapistaId(Long terapistaId) { this.terapistaId = terapistaId; }

    public Integer getDiaSemana() { return diaSemana; }
    public void setDiaSemana(Integer diaSemana) { this.diaSemana = diaSemana; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
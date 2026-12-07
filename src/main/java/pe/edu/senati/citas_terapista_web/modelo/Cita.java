package pe.edu.senati.citas_terapista_web.modelo;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Los ids de la clase 2 ahora son objetos: cita.getCliente() */
@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // el id lo genera la base (AUTO_INCREMENT)
    private Long id;

    @Column(name = "hora_programada", nullable = false)
    private LocalDateTime horaProgramada;

    @Column(nullable = false)
    private String estado;

    private Integer valoracion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // muchos citas -> un cliente
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // muchos citas -> un terapista
    @JoinColumn(name = "terapista_id")
    private Terapista terapista;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // muchos citas -> un servicio
    @JoinColumn(name = "servicio_id")
    private Servicio servicio;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getHoraProgramada() { return horaProgramada; }
    public void setHoraProgramada(LocalDateTime horaProgramada) { this.horaProgramada = horaProgramada; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getValoracion() { return valoracion; }
    public void setValoracion(Integer valoracion) { this.valoracion = valoracion; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Terapista getTerapista() { return terapista; }
    public void setTerapista(Terapista terapista) { this.terapista = terapista; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
}

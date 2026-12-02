package pe.edu.senati.citas_terapista_web.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    private Long id;
    private String email;
    private String password;

    @Column(name = "rol_id")
    private Long rolId;

    private Boolean activo;

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Long getRolId() { return rolId; }
    public Boolean getActivo() { return activo; }
}

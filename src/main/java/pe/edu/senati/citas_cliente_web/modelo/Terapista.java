package pe.edu.senati.citas_cliente_web.modelo;

import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

/** Entidad JPA: la clase Terapista de la clase 1, ahora unida a la tabla terapistas con anotaciones. */
@Entity
@Table(name = "terapistas")
public class Terapista {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // el id lo genera la base (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombres;

    @Column(nullable = false, length = 60)
    private String apellidos;

    @Column(nullable = false, unique = true)
    private String dni;

    @Column(length = 15)
    private String telefono;

    @Column(nullable = false)
    private Boolean activo;

    /** Muchos a muchos: Hibernate lee y escribe la tabla intermedia terapista_servicios por nosotros. */
    @ManyToMany  // LAZY por defecto: se cargan solo cuando se usan
    @JoinTable(name = "terapista_servicios",
            joinColumns = @JoinColumn(name = "terapista_id"),
            inverseJoinColumns = @JoinColumn(name = "servicio_id"))
    @JsonIgnore  // no se envía en el JSON (para eso está /api/terapistas/{id}/servicios)
    private Set<Servicio> servicios = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public Set<Servicio> getServicios() { return servicios; }
}

package pe.edu.senati.citas_cliente_web.modelo;

import java.math.BigDecimal;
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
@Table(name = "servicios")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // el id lo genera la base (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false, length = 80, unique = true)
    private String titulo;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false)
    private BigDecimal costo;

    @Column(nullable = false)
    private Integer duracion;

    @Column(length = 255)
    private String foto;

    @Column(nullable = false)
    private Boolean activo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getCosto() { return costo; }
    public void setCosto(BigDecimal costo) { this.costo = costo; }
    public Integer getDuracion() { return duracion; }
    public void setDuracion(Integer duracion) { this.duracion = duracion; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}

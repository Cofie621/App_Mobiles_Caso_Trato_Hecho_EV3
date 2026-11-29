package cl.tratohecho.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Empleado de la empresa (tabla usuarios). */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "tenant_id", nullable = false, length = 50)
    private String tenantId = "empresa";

    @Column(name = "correo", nullable = false, unique = true, length = 150)
    private String correo;

    @Column(name = "clave", nullable = false, length = 255)
    private String clave;

    @Column(name = "nombre_usuario", nullable = false, length = 150)
    private String nombreUsuario;

    // La fecha la pone MySQL (DEFAULT CURRENT_TIMESTAMP)
    @Column(name = "creado_en", insertable = false, updatable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime creadoEn;

    protected Usuario() { }

    public Usuario(String tenantId, String correo, String clave, String nombreUsuario) {
        this.tenantId = tenantId;
        this.correo = correo;
        this.clave = clave;
        this.nombreUsuario = nombreUsuario;
    }

    public Integer getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getCorreo() { return correo; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}

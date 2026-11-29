package cl.tratohecho.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Un registro por cada inicio de sesión (tabla historial_logins). */
@Entity
@Table(name = "historial_logins")
public class HistorialLogin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Relación con el empleado que inició sesión (FK usuario_id -> usuarios.id)
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "nombre_usuario", nullable = false, length = 150)
    private String nombreUsuario;

    @Column(name = "fecha_login", insertable = false, updatable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime fechaLogin;

    protected HistorialLogin() { }

    public HistorialLogin(Usuario usuario, String correo, String nombreUsuario) {
        this.usuario = usuario;
        this.correo = correo;
        this.nombreUsuario = nombreUsuario;
    }

    public Integer getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public String getCorreo() { return correo; }
    public String getNombreUsuario() { return nombreUsuario; }
}

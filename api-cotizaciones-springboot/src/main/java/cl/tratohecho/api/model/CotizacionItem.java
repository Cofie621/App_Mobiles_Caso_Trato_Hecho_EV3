package cl.tratohecho.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Producto cotizado para un cliente (tabla cotizacion_items). */
@Entity
@Table(name = "cotizacion_items")
public class CotizacionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "descripcion", nullable = false, length = 255)
    private String descripcion;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Se respeta el nombre exacto de la columna creada por Script.sql
    @Column(name = "NombreCliente", nullable = false, length = 150)
    private String nombreCliente;

    @Column(name = "creado_en", insertable = false, updatable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime creadoEn;

    protected CotizacionItem() { }

    public CotizacionItem(String descripcion, Double precio, Integer cantidad, String nombreCliente) {
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidad = cantidad;
        this.nombreCliente = nombreCliente;
    }

    public Integer getId() { return id; }
    public String getDescripcion() { return descripcion; }
    public Double getPrecio() { return precio; }
    public Integer getCantidad() { return cantidad; }
    public String getNombreCliente() { return nombreCliente; }
}

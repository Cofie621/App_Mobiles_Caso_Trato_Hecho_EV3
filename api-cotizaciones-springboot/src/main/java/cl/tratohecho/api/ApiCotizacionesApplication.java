package cl.tratohecho.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del microservicio Spring Boot de Trato Hecho.
 * Reemplaza a la antigua API Node/Express manteniendo las mismas rutas y el mismo JSON,
 * por lo que la app Android no necesita cambios para conectarse.
 */
@SpringBootApplication
public class ApiCotizacionesApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiCotizacionesApplication.class, args);
    }
}

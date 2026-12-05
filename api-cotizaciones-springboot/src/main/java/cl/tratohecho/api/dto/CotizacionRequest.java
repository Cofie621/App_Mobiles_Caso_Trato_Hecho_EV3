package cl.tratohecho.api.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Cuerpo de POST /api/cotizaciones (mismos campos que CotizacionRequest de la app). */
public record CotizacionRequest(
        String tenantId,
        String moneda,
        @NotEmpty(message = "No se enviaron ítems para guardar") List<ItemDto> items,
        Double subtotal,
        Double impuesto,
        Double total
) { }

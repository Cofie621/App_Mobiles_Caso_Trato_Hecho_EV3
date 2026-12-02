package cl.tratohecho.api.dto;

import cl.tratohecho.api.model.CotizacionItem;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Ítem de cotización tal como viaja en el JSON.
 * "NombreCliente" va con mayúscula porque así se llama el campo en CotizacionItem de la app.
 * "id" se devuelve en el GET para que la app sepa qué fila eliminar (en el POST se ignora).
 */
public record ItemDto(
        Integer id,
        String descripcion,
        Double precio,
        Integer cantidad,
        @JsonProperty("NombreCliente") @JsonAlias("nombreCliente") String nombreCliente
) {
    public static ItemDto desde(CotizacionItem item) {
        return new ItemDto(item.getId(), item.getDescripcion(), item.getPrecio(), item.getCantidad(), item.getNombreCliente());
    }
}

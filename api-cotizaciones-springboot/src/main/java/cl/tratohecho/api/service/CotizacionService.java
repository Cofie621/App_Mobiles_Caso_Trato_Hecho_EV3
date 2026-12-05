package cl.tratohecho.api.service;

import cl.tratohecho.api.dto.CotizacionRequest;
import cl.tratohecho.api.dto.ItemDto;
import cl.tratohecho.api.model.CotizacionItem;
import cl.tratohecho.api.repository.CotizacionItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Guarda, lista, siembra iniciales si está vacío y elimina ítems de cotización. */
@Service
public class CotizacionService {

    private final CotizacionItemRepository items;

    public CotizacionService(CotizacionItemRepository items) {
        this.items = items;
    }

    @Transactional
    public int guardar(CotizacionRequest request) {
        List<CotizacionItem> nuevos = request.items().stream()
                .map(CotizacionService::aEntidad)
                .toList();
        items.saveAll(nuevos);
        return nuevos.size();
    }

    @Transactional
    public List<ItemDto> listar() {
        if (items.count() == 0) {
            List<CotizacionItem> iniciales = List.of(
                    new CotizacionItem("Teclado Mecánico RGB", 35990.0, 1, "Cliente Inicial"),
                    new CotizacionItem("Mouse Inalámbrico", 14990.0, 2, "Cliente Inicial"),
                    new CotizacionItem("Audífonos Gamer", 24990.0, 1, "Cliente Inicial")
            );
            items.saveAll(iniciales);
        }
        return items.findAllByOrderByIdAsc().stream().map(ItemDto::desde).toList();
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!items.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el ítem con id " + id);
        }
        items.deleteById(id);
    }

   static CotizacionItem aEntidad(ItemDto dto) {
        String descripcion = (dto.descripcion() == null || dto.descripcion().isBlank())
                ? "Producto sin nombre" : dto.descripcion().trim();
        double precio = dto.precio() == null ? 0.0 : dto.precio();
        int cantidadBruta = dto.cantidad() == null ? 1 : dto.cantidad();
        int cantidad = Math.max(1, Math.min(10, cantidadBruta));
        String cliente = (dto.nombreCliente() == null || dto.nombreCliente().isBlank())
                ? "Cliente General" : dto.nombreCliente().trim();
        return new CotizacionItem(descripcion, precio, cantidad, cliente);
    }
}
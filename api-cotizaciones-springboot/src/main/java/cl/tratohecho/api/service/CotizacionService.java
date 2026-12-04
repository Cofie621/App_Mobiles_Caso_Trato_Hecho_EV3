package cl.tratohecho.api.service;

import cl.tratohecho.api.dto.CotizacionRequest;
import cl.tratohecho.api.dto.ItemDto;
import cl.tratohecho.api.model.CotizacionItem;
import cl.tratohecho.api.repository.CotizacionItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Guarda y lista los ítems de cotización. */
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

    @Transactional(readOnly = true)
    public List<ItemDto> listar() {
        return items.findAllByOrderByIdAsc().stream().map(ItemDto::desde).toList();
    }

    /** Elimina el ítem con ese id. Devuelve false si no existía. */
    @Transactional
    public boolean eliminar(Integer id) {
        if (!items.existsById(id)) {
            return false;
        }
        items.deleteById(id);
        return true;
    }

    // Valores por defecto para datos incompletos (igual que la API anterior)
    static CotizacionItem aEntidad(ItemDto dto) {
        String descripcion = (dto.descripcion() == null || dto.descripcion().isBlank())
                ? "Producto sin nombre" : dto.descripcion().trim();
        double precio = dto.precio() == null ? 0.0 : dto.precio();
        int cantidad = (dto.cantidad() == null || dto.cantidad() <= 0) ? 1 : dto.cantidad();
        String cliente = (dto.nombreCliente() == null || dto.nombreCliente().isBlank())
                ? "Cliente General" : dto.nombreCliente().trim();
        return new CotizacionItem(descripcion, precio, cantidad, cliente);
    }
}

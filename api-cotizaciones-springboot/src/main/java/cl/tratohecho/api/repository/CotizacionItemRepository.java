package cl.tratohecho.api.repository;

import cl.tratohecho.api.model.CotizacionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CotizacionItemRepository extends JpaRepository<CotizacionItem, Integer> {
    // SELECT ... FROM cotizacion_items ORDER BY id ASC
    List<CotizacionItem> findAllByOrderByIdAsc();
}

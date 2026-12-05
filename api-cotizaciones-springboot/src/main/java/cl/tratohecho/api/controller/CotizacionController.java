package cl.tratohecho.api.controller;

import cl.tratohecho.api.dto.CotizacionRequest;
import cl.tratohecho.api.dto.ItemDto;
import cl.tratohecho.api.dto.RespuestaSimple;
import cl.tratohecho.api.service.CotizacionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    private final CotizacionService service;

    public CotizacionController(CotizacionService service) {
        this.service = service;
    }

    /** POST /api/cotizaciones → guarda los ítems; 400 si la lista viene vacía. */
    @PostMapping
    public RespuestaSimple guardar(@Valid @RequestBody CotizacionRequest request) {
        int guardados = service.guardar(request);
        return new RespuestaSimple(true, "Se guardaron " + guardados + " producto(s) en la base de datos");
    }

    /** GET /api/cotizaciones → todos los ítems ordenados por id. */
    @GetMapping
    public List<ItemDto> listar() {
        return service.listar();
    }

    /** DELETE /api/cotizaciones/{id} → elimina el ítem por id en la base de datos. */
    @DeleteMapping("/{id}")
    public ResponseEntity<RespuestaSimple> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.ok(new RespuestaSimple(true, "Producto eliminado correctamente"));
    }
}
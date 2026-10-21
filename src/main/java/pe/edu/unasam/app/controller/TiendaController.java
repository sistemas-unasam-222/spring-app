package pe.edu.unasam.app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.dto.response.ProductoTiendaDTO;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;

/**
 * Endpoints PÚBLICOS de la tienda en línea (no requieren sesión, ver
 * SecurityConfig). Solo exponen datos aptos para clientes.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tienda")
public class TiendaController {

    private final ProductosService productosService;

    // Catálogo de la tienda: sin precio de compra ni datos internos
    @GetMapping("/productos")
    public ResponseEntity<List<ProductoTiendaDTO>> productos() {
        return ResponseEntity.ok(productosService.listarParaTienda());
    }
}

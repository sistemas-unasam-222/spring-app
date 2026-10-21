package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.AjusteInventarioRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoInventarioResponseDTO;
import pe.edu.unasam.app.service.KardexService;

import java.util.List;

/**
 * Kardex (historial de stock) y ajustes manuales de inventario.
 * Solo el dueño (ver SecurityConfig).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inventario")
public class InventarioController {

    private final KardexService kardexService;

    // Movimientos de un producto, del más reciente al más antiguo
    @GetMapping("/kardex/{idProducto}")
    public ResponseEntity<List<MovimientoInventarioResponseDTO>> kardex(@PathVariable String idProducto) {
        return ResponseEntity.ok(kardexService.kardexDeProducto(idProducto));
    }

    // Ajuste por conteo físico o merma (producto dañado/perdido)
    @PostMapping("/ajustes")
    public ResponseEntity<MovimientoInventarioResponseDTO> ajustar(
            @Valid @RequestBody AjusteInventarioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(kardexService.ajustar(request));
    }
}

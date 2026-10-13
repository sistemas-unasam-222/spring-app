package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProductosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;


@RestController
@RequiredArgsConstructor

@RequestMapping("/api/productos")
public class ProductosController {

    private final ProductosService productosService;

    @PostMapping
    public ResponseEntity<ProductosResponseDTO> registrar(@Valid @RequestBody ProductosRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.registrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<ProductosResponseDTO>> listar() {
        return ResponseEntity.ok(productosService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productosService.obtener(id));
    }

    /** Productos con stock <= stock_minimo (alertas de reposición). */
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductosResponseDTO>> listarConStockBajo() {
        return ResponseEntity.ok(productosService.listarConStockBajo());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductosUpdateRequestDTO dto) {
        return ResponseEntity.ok(productosService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productosService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}

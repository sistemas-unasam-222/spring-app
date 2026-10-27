package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.response.ProductoVentaDTO;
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
import pe.edu.unasam.app.service.ImagenProductoService;
import pe.edu.unasam.app.service.ProductosService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequiredArgsConstructor

@RequestMapping("/api/productos")
public class ProductosController {

    private final ProductosService productosService;
    private final ImagenProductoService imagenProductoService;

    @PostMapping
    public ResponseEntity<ProductosResponseDTO> registrar(@Valid @RequestBody ProductosRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productosService.registrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<ProductosResponseDTO>> listar() {
        return ResponseEntity.ok(productosService.listar());
    }

    // 🔑 CAMBIO: @PathVariable String
    @GetMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> obtener(@PathVariable String id) {
        return ResponseEntity.ok(productosService.obtener(id));
    }

    // Catálogo para cajero y vendedor: vender y consultar, sin precio de compra
    @GetMapping("/catalogo-venta")
    public ResponseEntity<List<ProductoVentaDTO>> catalogoVenta() {
        return ResponseEntity.ok(productosService.listarParaVenta());
    }

    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductosResponseDTO>> listarConStockBajo() {
        return ResponseEntity.ok(productosService.listarConStockBajo());
    }

    // 🔑 CAMBIO: @PathVariable String
    @PatchMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> actualizar(
            @PathVariable String id,
            @Valid @RequestBody ProductosUpdateRequestDTO dto) {
        return ResponseEntity.ok(productosService.actualizar(id, dto));
    }

    // Foto del producto (solo el dueño, ver SecurityConfig): sube o reemplaza
    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductosResponseDTO> subirImagen(
            @PathVariable String id,
            @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(imagenProductoService.subirImagen(id, archivo));
    }

    // 🔑 CAMBIO: @PathVariable String
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        productosService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

}

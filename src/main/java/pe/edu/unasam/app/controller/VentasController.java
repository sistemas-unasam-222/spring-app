package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.AnularVentaRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.VentaRequestDTO;
import pe.edu.unasam.app.dto.response.VentaResponseDTO;
import pe.edu.unasam.app.service.VentasService;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentasController {

    private final VentasService ventasService;

    @PostMapping
    public ResponseEntity<VentaResponseDTO> registrarVenta(@Valid @RequestBody VentaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventasService.crearVenta(request));
    }

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listarVentas() {
        return ResponseEntity.ok(ventasService.listarVentas());
    }

    // Anular venta (cajero con el turno abierto, o el dueño)
    @PostMapping("/{id}/anular")
    public ResponseEntity<VentaResponseDTO> anularVenta(
            @PathVariable Long id, @Valid @RequestBody AnularVentaRequestDTO request) {
        return ResponseEntity.ok(ventasService.anularVenta(id, request.getMotivo()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> obtenerVenta(@PathVariable Long id) {
        return ResponseEntity.ok(ventasService.obtenerVenta(id));
    }
}
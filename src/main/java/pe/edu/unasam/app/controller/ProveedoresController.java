package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ProveedoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProveedorRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.ProveedoresResponseDTO;
import pe.edu.unasam.app.service.ProductosService;
import pe.edu.unasam.app.service.ProveedoresService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/proveedores")
public class ProveedoresController {

    private final ProveedoresService proveedoresService;

    @PostMapping
    public ResponseEntity<ProveedoresResponseDTO> registrar(
            @Valid @RequestBody ProveedoresRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedoresService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<ProveedoresResponseDTO>> listar() {
        return ResponseEntity.ok(proveedoresService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedoresResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(proveedoresService.obtener(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProveedoresResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequestUpdateDTO request) {
        return ResponseEntity.ok(proveedoresService.actualizar(id, request));
    }
}

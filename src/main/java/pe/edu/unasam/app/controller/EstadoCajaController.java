package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.EstadoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EstadoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EstadoCajaResponseDTO;
import pe.edu.unasam.app.service.EstadoCajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/estado-caja")
@RequiredArgsConstructor
public class EstadoCajaController {

    private final EstadoCajaService estadoCajaService;

    @PostMapping
    public ResponseEntity<EstadoCajaResponseDTO> crearEstadoCaja(@Valid @RequestBody EstadoCajaRequestDTO request) {
        return new ResponseEntity<>(estadoCajaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoCajaResponseDTO> obtenerEstadoCaja(@PathVariable Long id) {
        return ResponseEntity.ok(estadoCajaService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<EstadoCajaResponseDTO>> listarEstadosCaja() {
        return ResponseEntity.ok(estadoCajaService.listarTodos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstadoCajaResponseDTO> actualizarEstadoCaja(
            @PathVariable Long id,
            @Valid @RequestBody EstadoCajaUpdateRequestDTO request) {
        return ResponseEntity.ok(estadoCajaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEstadoCaja(@PathVariable Long id) {
        estadoCajaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
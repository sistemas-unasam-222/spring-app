package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.MovimientoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MovimientoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoCajaResponseDTO;
import pe.edu.unasam.app.service.MovimientoCajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movimientos-caja")
@RequiredArgsConstructor
public class MovimientoCajaController {

    private final MovimientoCajaService movimientoCajaService;

    @PostMapping
    public ResponseEntity<MovimientoCajaResponseDTO> registrarMovimiento(@Valid @RequestBody MovimientoCajaRequestDTO request) {
        return new ResponseEntity<>(movimientoCajaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MovimientoCajaResponseDTO>> listarMovimientos() {
        return ResponseEntity.ok(movimientoCajaService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoCajaResponseDTO> obtenerMovimiento(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoCajaService.obtenerPorId(id));
    }

    // Endpoint clave para que el Frontend muestre la lista de movimientos al cerrar la caja
    @GetMapping("/turno/{idTurno}")
    public ResponseEntity<List<MovimientoCajaResponseDTO>> listarPorTurno(@PathVariable Long idTurno) {
        return ResponseEntity.ok(movimientoCajaService.listarPorTurno(idTurno));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoCajaResponseDTO> actualizarMotivoMovimiento(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoCajaUpdateRequestDTO request) {
        return ResponseEntity.ok(movimientoCajaService.actualizar(id, request));
    }
}
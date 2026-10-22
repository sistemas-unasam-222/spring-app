package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResponseDTO;
import pe.edu.unasam.app.service.TurnoCajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turnos-caja")
@RequiredArgsConstructor
public class TurnoCajaController {

    private final TurnoCajaService turnoCajaService;

    // Abrir Caja
    @PostMapping
    public ResponseEntity<TurnoCajaResponseDTO> abrirCaja(@Valid @RequestBody TurnoCajaRequestDTO request) {
        return new ResponseEntity<>(turnoCajaService.crear(request), HttpStatus.CREATED);
    }

    // Listar todos los turnos
    @GetMapping
    public ResponseEntity<List<TurnoCajaResponseDTO>> listarTurnos() {
        return ResponseEntity.ok(turnoCajaService.listarTodos());
    }

    // Turno abierto del usuario que inició sesión (204 si no tiene ninguno)
    @GetMapping("/mio")
    public ResponseEntity<TurnoCajaResponseDTO> miTurno() {
        TurnoCajaResponseDTO turno = turnoCajaService.miTurnoAbierto();
        return turno == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(turno);
    }

    // Resumen para el arqueo: inicial, ventas en efectivo, otros medios, movimientos y esperado
    @GetMapping("/{id}/resumen")
    public ResponseEntity<TurnoCajaResumenDTO> resumen(@PathVariable Long id) {
        return ResponseEntity.ok(turnoCajaService.resumen(id));
    }

    // Obtener un turno específico
    @GetMapping("/{id}")
    public ResponseEntity<TurnoCajaResponseDTO> obtenerTurno(@PathVariable Long id) {
        return ResponseEntity.ok(turnoCajaService.obtenerPorId(id));
    }

    // Cerrar / Arquear Caja
    @PutMapping("/{id}")
    public ResponseEntity<TurnoCajaResponseDTO> cerrarCaja(
            @PathVariable Long id,
            @Valid @RequestBody TurnoCajaUpdateRequestDTO request) {
        return ResponseEntity.ok(turnoCajaService.actualizar(id, request));
    }
}
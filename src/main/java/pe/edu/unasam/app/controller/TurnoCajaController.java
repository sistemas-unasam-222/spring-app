package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.response.TurnoCajaHistorialDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResponseDTO;
import pe.edu.unasam.app.service.TurnoCajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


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

    // Turno abierto del usuario que inició sesión (204 si no tiene ninguno)
    @GetMapping("/mio")
    public ResponseEntity<TurnoCajaResponseDTO> miTurno() {
        TurnoCajaResponseDTO turno = turnoCajaService.miTurnoAbierto();
        return turno == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(turno);
    }

    // Historial de cierres entre dos fechas (por defecto, los últimos 30 días).
    // El dueño ve todos; cada cajero/vendedor, solo los suyos.
    @GetMapping("/historial")
    public ResponseEntity<List<TurnoCajaHistorialDTO>> historial(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        LocalDate fin = hasta != null ? hasta : LocalDate.now(ZoneId.of("America/Lima"));
        LocalDate inicio = desde != null ? desde : fin.minusDays(30);
        return ResponseEntity.ok(turnoCajaService.historial(inicio, fin));
    }

    // Resumen para el arqueo: inicial, ventas en efectivo, otros medios, movimientos y esperado
    @GetMapping("/{id}/resumen")
    public ResponseEntity<TurnoCajaResumenDTO> resumen(@PathVariable Long id) {
        return ResponseEntity.ok(turnoCajaService.resumen(id));
    }

    // Cerrar / Arquear Caja
    @PutMapping("/{id}")
    public ResponseEntity<TurnoCajaResponseDTO> cerrarCaja(
            @PathVariable Long id,
            @Valid @RequestBody TurnoCajaUpdateRequestDTO request) {
        return ResponseEntity.ok(turnoCajaService.actualizar(id, request));
    }
}
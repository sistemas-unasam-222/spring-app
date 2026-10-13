package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.CajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CajaResponseDTO;
import pe.edu.unasam.app.service.CajaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/caja")
@RequiredArgsConstructor
public class CajaController {

    private final CajaService cajaService;

    @PostMapping
    public ResponseEntity<CajaResponseDTO> crearCaja(@Valid @RequestBody CajaRequestDTO request) {
        return new ResponseEntity<>(cajaService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CajaResponseDTO> obtenerCaja(@PathVariable String id) {
        return ResponseEntity.ok(cajaService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<CajaResponseDTO>> listarCajas() {
        return ResponseEntity.ok(cajaService.listarTodas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CajaResponseDTO> actualizarCaja(
            @PathVariable String id,
            @Valid @RequestBody CajaUpdateRequestDTO request) {
        return ResponseEntity.ok(cajaService.actualizar(id, request));
    }
}
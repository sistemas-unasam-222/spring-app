package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.TipoComprobanteRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TipoComprobanteUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TipoComprobanteResponseDTO;
import pe.edu.unasam.app.service.TipoComprobanteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipo-comprobante")
@RequiredArgsConstructor
public class TipoComprobanteController {

    private final TipoComprobanteService tipoComprobanteService;

    @PostMapping
    public ResponseEntity<TipoComprobanteResponseDTO> crearTipoComprobante(@Valid @RequestBody TipoComprobanteRequestDTO request) {
        return new ResponseEntity<>(tipoComprobanteService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoComprobanteResponseDTO> obtenerTipoComprobante(@PathVariable Integer id) {
        return ResponseEntity.ok(tipoComprobanteService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<TipoComprobanteResponseDTO>> listarTiposComprobante() {
        return ResponseEntity.ok(tipoComprobanteService.listarTodos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoComprobanteResponseDTO> actualizarTipoComprobante(
            @PathVariable Integer id,
            @Valid @RequestBody TipoComprobanteUpdateRequestDTO request) {
        return ResponseEntity.ok(tipoComprobanteService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTipoComprobante(@PathVariable Integer id) {
        tipoComprobanteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
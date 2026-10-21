package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.MetodoPagoRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MetodoPagoUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MetodoPagoResponseDTO;
import pe.edu.unasam.app.service.MetodoPagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metodo-pago")
@RequiredArgsConstructor
public class MetodoPagoController {

    private final MetodoPagoService metodoPagoService;

    @PostMapping
    public ResponseEntity<MetodoPagoResponseDTO> crearMetodoPago(@Valid @RequestBody MetodoPagoRequestDTO request) {
        return new ResponseEntity<>(metodoPagoService.crear(request), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MetodoPagoResponseDTO> obtenerMetodoPago(@PathVariable Integer id) {
        return ResponseEntity.ok(metodoPagoService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<MetodoPagoResponseDTO>> listarMetodosPago() {
        return ResponseEntity.ok(metodoPagoService.listarTodos());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetodoPagoResponseDTO> actualizarMetodoPago(
            @PathVariable Integer id,
            @Valid @RequestBody MetodoPagoUpdateRequestDTO request) {
        return ResponseEntity.ok(metodoPagoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMetodoPago(@PathVariable Integer id) {
        metodoPagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
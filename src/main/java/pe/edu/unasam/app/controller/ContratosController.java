package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ContratosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ContratosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ContratosResponseDTO;
import pe.edu.unasam.app.service.ContratosService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/contratos")
public class ContratosController {

    private final ContratosService contratosService;

    @PostMapping
    public ResponseEntity<ContratosResponseDTO> registrar(
            @Valid @RequestBody ContratosRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contratosService.registrar(dto));
    }

    // ---- LEER ----
    @GetMapping
    public ResponseEntity<List<ContratosResponseDTO>> listar() {
        return ResponseEntity.ok(contratosService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContratosResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(contratosService.obtener(id));
    }

    @GetMapping("/colaborador/{idcolaborador}")
    public ResponseEntity<List<ContratosResponseDTO>> listarPorColaborador(
            @PathVariable Long idcolaborador) {
        return ResponseEntity.ok(contratosService.listarPorColaborador(idcolaborador));
    }

    // ---- ACTUALIZAR ----
    @PatchMapping("/{id}")
    public ResponseEntity<ContratosResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ContratosUpdateRequestDTO dto) {
        return ResponseEntity.ok(contratosService.actualizar(id, dto));
    }

    /*
    // ---- ELIMINAR ----
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        contratosService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    */
}

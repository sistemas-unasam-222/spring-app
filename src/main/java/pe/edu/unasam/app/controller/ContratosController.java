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

    // ---- ACTUALIZAR ----
    @PatchMapping("/{id}")
    public ResponseEntity<ContratosResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ContratosUpdateRequestDTO dto) {
        return ResponseEntity.ok(contratosService.actualizar(id, dto));
    }

}

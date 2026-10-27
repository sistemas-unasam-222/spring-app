package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;
import pe.edu.unasam.app.service.ComprasService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/compras")


public class ComprasController {

    private final ComprasService comprasService;

    @PostMapping
    public ResponseEntity<ComprasResponseDTO> registrar(@Valid @RequestBody ComprasRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comprasService.registrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<ComprasResponseDTO>> listar() {
        return ResponseEntity.ok(comprasService.listar());
    }

}





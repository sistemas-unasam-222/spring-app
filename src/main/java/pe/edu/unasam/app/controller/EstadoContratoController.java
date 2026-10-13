package pe.edu.unasam.app.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.response.EstadoContratoResponseDTO;
import pe.edu.unasam.app.service.EstadoContratoService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/estado-contrato")

public class EstadoContratoController {
    private final EstadoContratoService estadoContratoService;

    @GetMapping
    public ResponseEntity<List<EstadoContratoResponseDTO>> listar() {
        return ResponseEntity.ok(estadoContratoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoContratoResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(estadoContratoService.obtener(id));
    }
}

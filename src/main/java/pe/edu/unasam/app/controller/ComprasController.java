package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;
import pe.edu.unasam.app.service.ComprasService;

import java.time.LocalDate;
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

    @GetMapping("/{id}")
    public ResponseEntity<ComprasResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(comprasService.obtener(id));
    }

    @GetMapping("/proveedor/{idproveedor}")
    public ResponseEntity<List<ComprasResponseDTO>> listarPorProveedor(@PathVariable Long idproveedor) {
        return ResponseEntity.ok(comprasService.listarPorProveedor(idproveedor));
    }

    @GetMapping("/rango")
    public ResponseEntity<List<ComprasResponseDTO>> listarPorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(comprasService.listarPorRango(desde, hasta));
    }
}





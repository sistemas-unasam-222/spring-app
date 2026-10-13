package pe.edu.unasam.app.controller;

import pe.edu.unasam.app.dto.request.CompraRequestDTO;
import pe.edu.unasam.app.dto.response.CompraResponseDTO;
import pe.edu.unasam.app.service.CompraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compras")
@RequiredArgsConstructor
public class ComprasController {

    // Asegúrate de que el nombre coincida con tu interfaz Service
    private final CompraService compraService;

    @PostMapping
    public ResponseEntity<CompraResponseDTO> registrarCompra(@Valid @RequestBody CompraRequestDTO request) {
        CompraResponseDTO nuevaCompra = compraService.registrarCompra(request);
        return new ResponseEntity<>(nuevaCompra, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompraResponseDTO> obtenerCompraPorId(@PathVariable Long id) {
        return ResponseEntity.ok(compraService.obtenerPorId(id));
    }

    @GetMapping
    public ResponseEntity<List<CompraResponseDTO>> listarCompras() {
        return ResponseEntity.ok(compraService.listarTodas());
    }
}
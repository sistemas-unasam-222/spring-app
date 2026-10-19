package pe.edu.unasam.app.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.service.EstadoProductoService;

/**
 * Lista los estados de producto (Disponible, Agotado, ...). La usa el
 * formulario de Productos del dashboard para llenar el selector de estado.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/estado-producto")
public class EstadoProductoController {

    private final EstadoProductoService estadoProductoService;

    @GetMapping
    public ResponseEntity<List<EstadoProducto>> listar() {
        return ResponseEntity.ok(estadoProductoService.listarEstadoProducto());
    }
}

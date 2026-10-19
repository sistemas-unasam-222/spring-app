package pe.edu.unasam.app.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.service.CalidadProductoService;

/**
 * Lista las calidades de producto. La usa el formulario de Productos del
 * dashboard para llenar el selector de calidad.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/calidad-producto")
public class CalidadProductoController {

    private final CalidadProductoService calidadProductoService;

    @GetMapping
    public ResponseEntity<List<CalidadProducto>> listar() {
        return ResponseEntity.ok(calidadProductoService.listarCalidadProducto());
    }
}

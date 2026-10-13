    package pe.edu.unasam.app.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.entity.TipoEntidad;
import pe.edu.unasam.app.service.ProductosService;
import pe.edu.unasam.app.service.TipoEntidadService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tipo-entidad")
public class TipoEntidadController {

    private final TipoEntidadService tipoEntidadService;
    private final ProductosService productosService;

    @GetMapping("/listar")
    public ResponseEntity<List<TipoEntidad>> listarTipoEntidad(){
        List<TipoEntidad> tipoEntidad = tipoEntidadService.listarTipoEntidad();
        return ResponseEntity.ok(tipoEntidad);
    }
}

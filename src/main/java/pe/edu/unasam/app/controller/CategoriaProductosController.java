package pe.edu.unasam.app.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.service.CategoriaProductosService;

import java.util.List;

@RestController
@RequiredArgsConstructor


@RequestMapping("/api/categoria-productos")
public class CategoriaProductosController {

    private final CategoriaProductosService categoriaProductosService;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrarCategoriaProducto(@RequestBody CategoriaProductos categoriaProductos){
        CategoriaProductos nuevoCategoriaProductos = categoriaProductosService.registrarCategoriaProductos(categoriaProductos);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCategoriaProductos);
    }

    @GetMapping("/mostrar")
    public ResponseEntity<List<CategoriaProductos>> listarCategoriaProductos(){
        List<CategoriaProductos> categoriaProductos = categoriaProductosService.listarCategoriaProductos();
        return ResponseEntity.ok(categoriaProductos);
    }


}


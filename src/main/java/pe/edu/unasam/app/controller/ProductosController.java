package pe.edu.unasam.app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;


@RestController
@RequiredArgsConstructor

@RequestMapping("/api/productos")
public class ProductosController {

    private final ProductosService productosService;

    @GetMapping("/mostrar")
    public ResponseEntity<List<Productos>> listarProductos(){
        List<Productos> productos = productosService.listarProductos();
        return ResponseEntity.ok(productos);
    }

}

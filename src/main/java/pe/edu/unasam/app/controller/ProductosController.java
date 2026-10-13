// Ajusta el paquete según tu estructura
package pe.edu.unasam.app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;

// Importa tus DTOs y tu Service aquí
// import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
// import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
// import pe.edu.unasam.app.service.ProductosService;

@RestController
@RequestMapping("/api/productos") // Puedes cambiar la ruta base si lo deseas
@RequiredArgsConstructor // Lombok generará el constructor para inyectar ProductosService
public class ProductosController {

    private final ProductosService productosService;

    // 1. Listar todos los productos
    @GetMapping
    public ResponseEntity<List<ProductosResponseDTO>> listarProductos() {
        List<ProductosResponseDTO> productos = productosService.listarProductos();
        return ResponseEntity.ok(productos); // Devuelve HTTP 200 OK
    }

    // 2. Buscar producto por ID (Nota: el ID es String como indicaste)
    @GetMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> buscarProductoPorId(@PathVariable("id") String idProducto) {
        ProductosResponseDTO producto = productosService.buscarProductoPorId(idProducto);
        return ResponseEntity.ok(producto);
    }

    // 3. Buscar producto por Nombre (Usando Query Param: /api/productos/buscar?nombre=gloria)
    @GetMapping("/buscar")
    public ResponseEntity<ProductosResponseDTO> buscarProductoPorNombre(@RequestParam("nombre") String nombre) {
        ProductosResponseDTO producto = productosService.buscarProductoPorNombre(nombre);
        return ResponseEntity.ok(producto);
    }

    // 4. Registrar un nuevo producto
    @PostMapping
    public ResponseEntity<ProductosResponseDTO> registrarProducto(@RequestBody ProductosRequestDTO request) {
        ProductosResponseDTO nuevoProducto = productosService.registrarProducto(request);
        return new ResponseEntity<>(nuevoProducto, HttpStatus.CREATED); // Devuelve HTTP 201 Created
    }

    // 5. Actualizar un producto existente
    @PutMapping("/{id}")
    public ResponseEntity<ProductosResponseDTO> actualizarProducto(
            @PathVariable("id") String id,
            @RequestBody ProductosRequestDTO request) {

        ProductosResponseDTO productoActualizado = productosService.actualizarProducto(id, request);
        return ResponseEntity.ok(productoActualizado);
    }
}
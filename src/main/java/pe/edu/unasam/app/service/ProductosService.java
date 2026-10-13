package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.Productos;

import java.util.List;
import java.util.Optional;

public interface ProductosService {

    ProductosResponseDTO registrarProducto(ProductosRequestDTO request);
    // Nota: El ID ahora es String
    ProductosResponseDTO buscarProductoPorId(String idProducto);
    ProductosResponseDTO buscarProductoPorNombre(String nombre);
    List<ProductosResponseDTO> listarProductos();
    ProductosResponseDTO actualizarProducto(String id, ProductosRequestDTO request);
}

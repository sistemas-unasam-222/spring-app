package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.ProductoTiendaDTO;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProductosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.Productos;

import java.util.List;
import java.util.Optional;

public interface ProductosService {

    ProductosResponseDTO registrar(ProductosRequestDTO dto);
    ProductosResponseDTO obtener(String id);              // 🔑 String
    List<ProductosResponseDTO> listar();

    // Catálogo público de la tienda (sin precio de compra ni datos internos)
    List<ProductoTiendaDTO> listarParaTienda();
    List<ProductosResponseDTO> listarConStockBajo();
    ProductosResponseDTO actualizar(String id, ProductosUpdateRequestDTO dto); // 🔑 String
    void eliminar(String id);
}



package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProductosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.Productos;

import java.util.List;
import java.util.Optional;

public interface ProductosService {

    ProductosResponseDTO registrar(ProductosRequestDTO dto);
    ProductosResponseDTO obtener(Long id);
    List<ProductosResponseDTO> listar();
    List<ProductosResponseDTO> listarConStockBajo();
    ProductosResponseDTO actualizar(Long id, ProductosUpdateRequestDTO dto);
    void eliminar(Long id);
}



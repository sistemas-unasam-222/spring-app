package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.ProductoVentaDTO;
import pe.edu.unasam.app.dto.response.ProductoTiendaDTO;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProductosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;

import java.util.List;

public interface ProductosService {

    ProductosResponseDTO registrar(ProductosRequestDTO dto);
    ProductosResponseDTO obtener(String id);              // 🔑 String
    List<ProductosResponseDTO> listar();

    // Catálogo público de la tienda (sin precio de compra ni datos internos)
    List<ProductoTiendaDTO> listarParaTienda();

    // Catálogo para el personal que vende (sin precio de compra ni stock mínimo)
    List<ProductoVentaDTO> listarParaVenta();
    ProductosResponseDTO actualizar(String id, ProductosUpdateRequestDTO dto); // 🔑 String
}



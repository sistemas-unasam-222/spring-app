package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.VentaRequestDTO;
import pe.edu.unasam.app.dto.response.VentaResponseDTO;

import java.util.List;

public interface VentasService {
    VentaResponseDTO crearVenta(VentaRequestDTO request);
    VentaResponseDTO obtenerVenta(Long id);
    List<VentaResponseDTO> listarVentas();

    // Anula la venta: devuelve el stock, la saca del arqueo y la deja en el kardex
    VentaResponseDTO anularVenta(Long id, String motivo);
}
package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.CompraRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;

import java.util.List;

public interface CompraService {
    ComprasResponseDTO registrarCompra(CompraRequestDTO request);
    ComprasResponseDTO obtenerPorId(Long id);
    List<ComprasResponseDTO> listarTodas();
}

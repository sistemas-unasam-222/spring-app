package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.CompraRequestDTO;
import pe.edu.unasam.app.dto.response.CompraResponseDTO;

import java.util.List;

public interface CompraService {
    CompraResponseDTO registrarCompra(CompraRequestDTO request);
    CompraResponseDTO obtenerPorId(Long id);
    List<CompraResponseDTO> listarTodas();
}

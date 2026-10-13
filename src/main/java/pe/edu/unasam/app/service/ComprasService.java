package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface ComprasService {

    ComprasResponseDTO registrar(ComprasRequestDTO dto);
    ComprasResponseDTO obtener(Long id);
    List<ComprasResponseDTO> listar();
    List<ComprasResponseDTO> listarPorProveedor(Long idproveedor);
    List<ComprasResponseDTO> listarPorRango(LocalDate desde, LocalDate hasta);
}



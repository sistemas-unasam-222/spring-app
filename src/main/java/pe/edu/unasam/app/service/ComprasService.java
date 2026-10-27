package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;

import java.util.List;

public interface ComprasService {

    ComprasResponseDTO registrar(ComprasRequestDTO dto);
    ComprasResponseDTO obtener(Long id);
    List<ComprasResponseDTO> listar();
}



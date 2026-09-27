package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.EstadoContratoResponseDTO;

import java.util.List;

public interface EstadoContratoService {
    List<EstadoContratoResponseDTO> listar();
    EstadoContratoResponseDTO obtener(Integer id);
}

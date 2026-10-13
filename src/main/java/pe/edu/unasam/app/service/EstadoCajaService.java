package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.EstadoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EstadoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EstadoCajaResponseDTO;

import java.util.List;

public interface EstadoCajaService {
    EstadoCajaResponseDTO crear(EstadoCajaRequestDTO request);
    EstadoCajaResponseDTO obtenerPorId(Long id);
    List<EstadoCajaResponseDTO> listarTodos();
    EstadoCajaResponseDTO actualizar(Long id, EstadoCajaUpdateRequestDTO request);
    void eliminar(Long id);
}
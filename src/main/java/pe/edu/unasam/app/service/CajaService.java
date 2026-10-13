package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.CajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CajaResponseDTO;
import java.util.List;

public interface CajaService {
    CajaResponseDTO crear(CajaRequestDTO request);
    CajaResponseDTO obtenerPorId(String id);
    List<CajaResponseDTO> listarTodas();
    CajaResponseDTO actualizar(String id, CajaUpdateRequestDTO request);
}
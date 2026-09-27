package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.CargosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CargosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CargosResponseDTO;

import java.util.List;

public interface CargosService {
    CargosResponseDTO registrar(CargosRequestDTO dto);
    CargosResponseDTO obtener(Integer id);
    List<CargosResponseDTO> listar();
    CargosResponseDTO actualizar(Integer id, CargosUpdateRequestDTO dto);

    void eliminar(Integer id);
}

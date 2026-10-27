package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.SeriesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.SeriesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.SeriesResponseDTO;

import java.util.List;

public interface SeriesService {
    SeriesResponseDTO crear(SeriesRequestDTO request);
    List<SeriesResponseDTO> listarTodas();
    SeriesResponseDTO actualizar(Integer id, SeriesUpdateRequestDTO request);
}
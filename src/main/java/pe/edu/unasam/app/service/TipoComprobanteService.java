package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.TipoComprobanteRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TipoComprobanteUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TipoComprobanteResponseDTO;
import java.util.List;

public interface TipoComprobanteService {
    TipoComprobanteResponseDTO crear(TipoComprobanteRequestDTO request);
    TipoComprobanteResponseDTO obtenerPorId(Integer id);
    List<TipoComprobanteResponseDTO> listarTodos();
    TipoComprobanteResponseDTO actualizar(Integer id, TipoComprobanteUpdateRequestDTO request);
    void eliminar(Integer id);
}
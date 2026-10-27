package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.MetodoPagoRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MetodoPagoUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MetodoPagoResponseDTO;

import java.util.List;

public interface MetodoPagoService {
    MetodoPagoResponseDTO crear(MetodoPagoRequestDTO request);
    List<MetodoPagoResponseDTO> listarTodos();
    MetodoPagoResponseDTO actualizar(Integer id, MetodoPagoUpdateRequestDTO request);
}
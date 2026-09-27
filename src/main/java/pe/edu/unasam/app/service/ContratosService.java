package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ContratosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ContratosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ContratosResponseDTO;

import java.util.List;

public interface ContratosService {

    ContratosResponseDTO registrar(ContratosRequestDTO dto);
    ContratosResponseDTO obtener(Long idcontrato);
    List<ContratosResponseDTO> listar();
    List<ContratosResponseDTO> listarPorColaborador(Long idcolaborador);
    ContratosResponseDTO actualizar(Long idcontrato, ContratosUpdateRequestDTO dto);


    // void eliminar(Long idcontrato);
}

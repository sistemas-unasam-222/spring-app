package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ColaboradoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ColaboradoresUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ColaboradoresResponseDTO;

import java.util.List;

public interface ColaboradoresService {

    ColaboradoresResponseDTO registrarColaborador(ColaboradoresRequestDTO colaboradoresRequestDTO);

    ColaboradoresResponseDTO buscarColaboradorPorId(Long idTercero);

    List<ColaboradoresResponseDTO> listarColaboradores();

    ColaboradoresResponseDTO actualizarColaborador(Long idTercero, ColaboradoresUpdateRequestDTO colaboradoresUpdateRequestDTO);

}

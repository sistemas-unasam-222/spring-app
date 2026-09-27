package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ClientesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ClientesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ClientesResponseDTO;

import java.util.List;

public interface ClientesService {

    ClientesResponseDTO guardarCliente(ClientesRequestDTO clientesRequestDTO);

    ClientesResponseDTO buscarPorId(Long idTercero);

    List<ClientesResponseDTO> listarClientes();

    ClientesResponseDTO actualizarCliente(Long idTercero, ClientesUpdateRequestDTO clientesUpdateRequestDTO);

}

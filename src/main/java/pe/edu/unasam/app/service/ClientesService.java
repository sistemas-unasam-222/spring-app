package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ClienteRapidoRequestDTO;
import pe.edu.unasam.app.dto.request.ClientesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ClientesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ClientesResponseDTO;

import java.util.List;

public interface ClientesService {

    ClientesResponseDTO guardarCliente(ClientesRequestDTO clientesRequestDTO);

    ClientesResponseDTO buscarPorId(Long idTercero);

    List<ClientesResponseDTO> listarClientes();

    // Cliente por DNI/RUC (404 si ese documento no es cliente)
    ClientesResponseDTO buscarPorDocumento(String documento);

    // Crea persona/empresa (si no existe) y la registra como cliente en un paso
    ClientesResponseDTO registroRapido(ClienteRapidoRequestDTO request);

    // Cliente genérico para ventas sin DNI; se crea si todavía no existe
    ClientesResponseDTO obtenerClienteVarios();

    ClientesResponseDTO actualizarCliente(Long idTercero, ClientesUpdateRequestDTO clientesUpdateRequestDTO);

}

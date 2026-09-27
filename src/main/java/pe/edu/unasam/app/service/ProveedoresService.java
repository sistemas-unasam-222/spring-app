package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.ProveedoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProveedorRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.ProveedoresResponseDTO;

import java.util.List;

public interface ProveedoresService {

    ProveedoresResponseDTO registrar(ProveedoresRequestDTO proveedoresRequestDTO);

    ProveedoresResponseDTO obtener(Long idtercero);

    List<ProveedoresResponseDTO> listar();

    ProveedoresResponseDTO actualizar(Long idtercero, ProveedorRequestUpdateDTO proveedorRequestUpdateDTO);
}

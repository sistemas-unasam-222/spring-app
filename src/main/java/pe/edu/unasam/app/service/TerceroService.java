package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.EmpresasRequestDTO;
import pe.edu.unasam.app.dto.request.PersonasRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EmpresasUpdateRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.PersonasUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EmpresasResponseDTO;
import pe.edu.unasam.app.dto.response.PersonasResponseDTO;
import pe.edu.unasam.app.dto.response.TercerosResponseDTO;

import java.util.List;

public interface TerceroService {

    TercerosResponseDTO crearPersona(PersonasRequestDTO personasRequestDTO);

    TercerosResponseDTO crearEmpresa(EmpresasRequestDTO empresasRequestDTO);

    TercerosResponseDTO buscarTerceroPorId(Long idTercero);

    List<TercerosResponseDTO> listarTerceros();

    List<PersonasResponseDTO> listarPersonas();

    List<EmpresasResponseDTO> listarEmpresas();

    PersonasResponseDTO actualizarPersona(Long idTercero, PersonasUpdateRequestDTO personasUpdateRequestDTO);

    EmpresasResponseDTO actualizarEmpresa(Long idTercero, EmpresasUpdateRequestDTO empresasUpdateRequestDTO);

}

package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.ConsultaDniResponseDTO;
import pe.edu.unasam.app.dto.response.ConsultaRucResponseDTO;

public interface ConsultaDocumentoService {
    ConsultaDniResponseDTO consultarDni(String dni);
    ConsultaRucResponseDTO consultarRuc(String ruc);
}

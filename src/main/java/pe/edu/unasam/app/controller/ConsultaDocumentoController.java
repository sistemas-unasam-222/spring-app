package pe.edu.unasam.app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.dto.response.ConsultaDniResponseDTO;
import pe.edu.unasam.app.dto.response.ConsultaRucResponseDTO;
import pe.edu.unasam.app.service.ConsultaDocumentoService;

/**
 * Consulta de documentos en RENIEC / SUNAT para autocompletar los datos del
 * cliente al vender (el frontend llama aquí; el token queda en el backend).
 *   GET /api/consultas/dni/{dni}
 *   GET /api/consultas/ruc/{ruc}
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/consultas")
public class ConsultaDocumentoController {

    private final ConsultaDocumentoService consultaDocumentoService;

    @GetMapping("/dni/{dni}")
    public ResponseEntity<ConsultaDniResponseDTO> consultarDni(@PathVariable String dni) {
        return ResponseEntity.ok(consultaDocumentoService.consultarDni(dni));
    }

    @GetMapping("/ruc/{ruc}")
    public ResponseEntity<ConsultaRucResponseDTO> consultarRuc(@PathVariable String ruc) {
        return ResponseEntity.ok(consultaDocumentoService.consultarRuc(ruc));
    }
}

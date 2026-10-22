package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.NegocioDTO;
import pe.edu.unasam.app.entity.Negocio;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.NegocioRepository;

/**
 * Datos del negocio para los tickets. Leer: todo el personal (para imprimir).
 * Guardar: solo el dueño (ver SecurityConfig).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/negocio")
public class NegocioController {

    private final NegocioRepository negocioRepository;

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<NegocioDTO> obtener() {
        Negocio n = negocioRepository.findById(Negocio.ID_UNICO)
                .orElseThrow(() -> new RecursoNoEncontradoExeption(
                        "Faltan los datos del negocio: regístralos en Configuración > Datos del negocio."));
        return ResponseEntity.ok(aDto(n));
    }

    @PutMapping
    @Transactional
    public ResponseEntity<NegocioDTO> guardar(@Valid @RequestBody NegocioDTO dto) {
        Negocio n = negocioRepository.findById(Negocio.ID_UNICO)
                .orElseGet(() -> Negocio.builder().idNegocio(Negocio.ID_UNICO).build());
        n.setRazonSocial(dto.getRazonSocial().trim());
        n.setNombreComercial(vacioANull(dto.getNombreComercial()));
        n.setRuc(vacioANull(dto.getRuc()));
        n.setDireccion(vacioANull(dto.getDireccion()));
        n.setTelefono(vacioANull(dto.getTelefono()));
        n.setMensajeTicket(vacioANull(dto.getMensajeTicket()));
        return ResponseEntity.ok(aDto(negocioRepository.save(n)));
    }

    private NegocioDTO aDto(Negocio n) {
        return NegocioDTO.builder()
                .razonSocial(n.getRazonSocial())
                .nombreComercial(n.getNombreComercial())
                .ruc(n.getRuc())
                .direccion(n.getDireccion())
                .telefono(n.getTelefono())
                .mensajeTicket(n.getMensajeTicket())
                .build();
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

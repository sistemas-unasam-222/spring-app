package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.request.TipoComprobanteRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TipoComprobanteUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TipoComprobanteResponseDTO;
import pe.edu.unasam.app.entity.TipoComprobante;
import pe.edu.unasam.app.repository.TipoComprobanteRepository;
import pe.edu.unasam.app.service.TipoComprobanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TipoComprobanteServiceImpl implements TipoComprobanteService {

    private final TipoComprobanteRepository tipoComprobanteRepository;

    @Override
    @Transactional
    public TipoComprobanteResponseDTO crear(TipoComprobanteRequestDTO request) {
        if (tipoComprobanteRepository.existsByTipoComprobanteIgnoreCase(request.getTipoComprobante())) {
            throw new RuntimeException("El tipo de comprobante '" + request.getTipoComprobante() + "' ya existe.");
        }

        TipoComprobante tipoComprobante = new TipoComprobante();
        tipoComprobante.setTipoComprobante(request.getTipoComprobante());

        return mapearAResponse(tipoComprobanteRepository.save(tipoComprobante));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoComprobanteResponseDTO obtenerPorId(Long id) {
        TipoComprobante tipoComprobante = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));
        return mapearAResponse(tipoComprobante);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoComprobanteResponseDTO> listarTodos() {
        return tipoComprobanteRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TipoComprobanteResponseDTO actualizar(Long id, TipoComprobanteUpdateRequestDTO request) {
        TipoComprobante existente = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));

        // Validar que el nuevo nombre no choque con otro registro diferente
        tipoComprobanteRepository.findByTipoComprobanteIgnoreCase(request.getTipoComprobante())
                .ifPresent(tipo -> {
                    if (!tipo.getIdTipoComprobante().equals(id)) {
                        throw new RuntimeException("Ya existe otro comprobante con el nombre '" + request.getTipoComprobante() + "'.");
                    }
                });

        existente.setTipoComprobante(request.getTipoComprobante());
        return mapearAResponse(tipoComprobanteRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        TipoComprobante existente = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));

        // El motor de base de datos bloqueará esto automáticamente si el comprobante
        // ya fue usado en la tabla "ventas" (DataIntegrityViolationException).
        tipoComprobanteRepository.delete(existente);
    }

    private TipoComprobanteResponseDTO mapearAResponse(TipoComprobante tipoComprobante) {
        return TipoComprobanteResponseDTO.builder()
                .idTipoComprobante(tipoComprobante.getIdTipoComprobante())
                .tipoComprobante(tipoComprobante.getTipoComprobante())
                .build();
    }
}
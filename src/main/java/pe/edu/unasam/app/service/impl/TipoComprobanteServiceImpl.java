package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.dto.request.TipoComprobanteRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TipoComprobanteUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TipoComprobanteResponseDTO;
import pe.edu.unasam.app.entity.TipoComprobante;
import pe.edu.unasam.app.repository.TipoComprobanteRepository;
import pe.edu.unasam.app.service.TipoComprobanteService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TipoComprobanteServiceImpl implements TipoComprobanteService {

    private final TipoComprobanteRepository tipoComprobanteRepository;

    @Override
    @Transactional
    public TipoComprobanteResponseDTO crear(TipoComprobanteRequestDTO request) {
        String nombreLimpio = request.getTipoComprobante().trim();
        if (tipoComprobanteRepository.existsByTipoComprobanteIgnoreCase(nombreLimpio)) {
            throw new RuntimeException("El tipo de comprobante '" + nombreLimpio + "' ya existe.");
        }

        TipoComprobante entidad = TipoComprobante.builder()
                .tipoComprobante(nombreLimpio)
                .build();

        return mapearAResponse(tipoComprobanteRepository.save(entidad));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoComprobanteResponseDTO obtenerPorId(Integer id) {
        TipoComprobante entidad = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));
        return mapearAResponse(entidad);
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
    public TipoComprobanteResponseDTO actualizar(Integer id, TipoComprobanteUpdateRequestDTO request) {
        TipoComprobante existente = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));

        String nombreLimpio = request.getTipoComprobante().trim();
        tipoComprobanteRepository.findByTipoComprobanteIgnoreCase(nombreLimpio)
                .ifPresent(encontrado -> {
                    if (!encontrado.getIdTipoComprobante().equals(id)) {
                        throw new RuntimeException("Ya existe otro comprobante con el nombre '" + nombreLimpio + "'.");
                    }
                });

        existente.setTipoComprobante(nombreLimpio);
        return mapearAResponse(tipoComprobanteRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        TipoComprobante existente = tipoComprobanteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + id));
        tipoComprobanteRepository.delete(existente);
    }

    private TipoComprobanteResponseDTO mapearAResponse(TipoComprobante entidad) {
        return TipoComprobanteResponseDTO.builder()
                .idTipoComprobante(Long.valueOf(entidad.getIdTipoComprobante()))
                .tipoComprobante(entidad.getTipoComprobante())
                .build();
    }
}
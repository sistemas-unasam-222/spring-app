package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.dto.request.SeriesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.SeriesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.SeriesResponseDTO;
import pe.edu.unasam.app.entity.Series;
import pe.edu.unasam.app.entity.TipoComprobante;
import pe.edu.unasam.app.repository.SeriesRepository;
import pe.edu.unasam.app.repository.TipoComprobanteRepository;
import pe.edu.unasam.app.service.SeriesService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeriesServiceImpl implements SeriesService {

    private final SeriesRepository seriesRepository;
    private final TipoComprobanteRepository tipoComprobanteRepository;

    @Override
    @Transactional
    public SeriesResponseDTO crear(SeriesRequestDTO request) {
        String codigoSerie = request.getSerie().trim().toUpperCase();

        if (seriesRepository.existsBySerieIgnoreCase(codigoSerie)) {
            throw new RuntimeException("La serie '" + codigoSerie + "' ya está registrada.");
        }

        TipoComprobante tipoComprobante = tipoComprobanteRepository.findById(request.getIdTipoComprobante())
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + request.getIdTipoComprobante()));

        Series nuevaSerie = Series.builder()
                .serie(codigoSerie)
                .tipoComprobante(tipoComprobante)
                .build();

        return mapearAResponse(seriesRepository.save(nuevaSerie));
    }

    @Override
    @Transactional(readOnly = true)
    public SeriesResponseDTO obtenerPorId(Integer id) {
        Series serie = seriesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada con ID: " + id));
        return mapearAResponse(serie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeriesResponseDTO> listarTodas() {
        return seriesRepository.listarConTipo().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeriesResponseDTO> listarPorTipoComprobante(Integer idTipoComprobante) {
        return seriesRepository.findByTipoComprobante_IdTipoComprobante(idTipoComprobante).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SeriesResponseDTO actualizar(Integer id, SeriesUpdateRequestDTO request) {
        Series existente = seriesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada con ID: " + id));

        String codigoSerie = request.getSerie().trim().toUpperCase();

        seriesRepository.findBySerieIgnoreCase(codigoSerie)
                .ifPresent(encontrada -> {
                    if (!encontrada.getIdSerie().equals(id)) {
                        throw new RuntimeException("Ya existe otro registro con la serie '" + codigoSerie + "'.");
                    }
                });

        TipoComprobante tipoComprobante = tipoComprobanteRepository.findById(request.getIdTipoComprobante())
                .orElseThrow(() -> new RuntimeException("Tipo de comprobante no encontrado con ID: " + request.getIdTipoComprobante()));

        existente.setSerie(codigoSerie);
        existente.setTipoComprobante(tipoComprobante);

        return mapearAResponse(seriesRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Series existente = seriesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Serie no encontrada con ID: " + id));
        seriesRepository.delete(existente);
    }

    private SeriesResponseDTO mapearAResponse(Series entidad) {
        return SeriesResponseDTO.builder()
                .idSerie(entidad.getIdSerie())
                .serie(entidad.getSerie())
                .idTipoComprobante(entidad.getTipoComprobante().getIdTipoComprobante())
                .tipoComprobante(entidad.getTipoComprobante().getTipoComprobante())
                .build();
    }
}
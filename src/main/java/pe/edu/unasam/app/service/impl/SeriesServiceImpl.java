package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.VentasRepository;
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
    private final VentasRepository ventasRepository;

    @Override
    @Transactional
    public SeriesResponseDTO crear(SeriesRequestDTO request) {
        String codigoSerie = codigoValido(request.getSerie());

        if (seriesRepository.existsBySerieIgnoreCase(codigoSerie)) {
            throw new RecursoDuplicadoExeption("La serie '" + codigoSerie + "' ya está registrada.");
        }

        TipoComprobante tipoComprobante = tipoComprobanteRepository.findById(request.getIdTipoComprobante())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tipo de comprobante no encontrado con ID: " + request.getIdTipoComprobante()));

        Series nuevaSerie = Series.builder()
                .serie(codigoSerie)
                .tipoComprobante(tipoComprobante)
                .build();

        return mapearAResponse(seriesRepository.save(nuevaSerie));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeriesResponseDTO> listarTodas() {
        return seriesRepository.listarConTipo().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SeriesResponseDTO actualizar(Integer id, SeriesUpdateRequestDTO request) {
        Series existente = seriesRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Serie no encontrada con ID: " + id));

        String codigoSerie = codigoValido(request.getSerie());

        seriesRepository.findBySerieIgnoreCase(codigoSerie)
                .ifPresent(encontrada -> {
                    if (!encontrada.getIdSerie().equals(id)) {
                        throw new RecursoDuplicadoExeption("Ya existe otro registro con la serie '" + codigoSerie + "'.");
                    }
                });

        TipoComprobante tipoComprobante = tipoComprobanteRepository.findById(request.getIdTipoComprobante())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tipo de comprobante no encontrado con ID: " + request.getIdTipoComprobante()));

        // Con ventas ya emitidas, cambiar el código o el tipo alteraría
        // comprobantes que ya se entregaron: para otro tipo, crear otra serie
        boolean cambia = !existente.getSerie().equalsIgnoreCase(codigoSerie)
                || !existente.getTipoComprobante().getIdTipoComprobante().equals(tipoComprobante.getIdTipoComprobante());
        if (cambia && ventasRepository.existsBySerie_IdSerie(id))
            throw new ReglaDeNegocioExeption("La serie " + existente.getSerie()
                    + " ya tiene ventas emitidas: no se puede cambiar su código ni su tipo. Crea una serie nueva.");

        existente.setSerie(codigoSerie);
        existente.setTipoComprobante(tipoComprobante);

        return mapearAResponse(seriesRepository.save(existente));
    }

    // Exactamente 4 letras o números ("  B1" pasaba la validación de tamaño
    // con los espacios y quedaba como "B1")
    private static String codigoValido(String serie) {
        String codigo = serie == null ? "" : serie.trim().toUpperCase();
        if (!codigo.matches("[A-Z0-9]{4}"))
            throw new ReglaDeNegocioExeption("La serie debe tener exactamente 4 letras o números (ej. B001).");
        return codigo;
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
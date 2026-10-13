package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.request.CajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CajaResponseDTO;
import pe.edu.unasam.app.entity.Caja;
import pe.edu.unasam.app.entity.EstadoCaja;
import pe.edu.unasam.app.repository.CajaRepository;
import pe.edu.unasam.app.repository.EstadoCajaRepository;
import pe.edu.unasam.app.service.CajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CajaServiceImpl implements CajaService {

    private final CajaRepository cajaRepository;
    private final EstadoCajaRepository estadoCajaRepository;

    @Override
    @Transactional
    public CajaResponseDTO crear(CajaRequestDTO request) {
        if (cajaRepository.existsById(request.getIdCaja())) {
            throw new RuntimeException("La caja con ID '" + request.getIdCaja() + "' ya existe.");
        }

        EstadoCaja estadoCaja = estadoCajaRepository.findById(request.getIdEstadoCaja())
                .orElseThrow(() -> new RuntimeException("El estado de caja con ID " + request.getIdEstadoCaja() + " no existe."));

        Caja caja = new Caja();
        caja.setIdCaja(request.getIdCaja());
        caja.setNombreCaja(request.getNombreCaja());
        caja.setNumero(request.getNumero());
        caja.setEstadoCaja(estadoCaja);

        return mapearAResponse(cajaRepository.save(caja));
    }

    @Override
    @Transactional(readOnly = true)
    public CajaResponseDTO obtenerPorId(String id) {
        Caja caja = cajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caja no encontrada con ID: " + id));
        return mapearAResponse(caja);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CajaResponseDTO> listarTodas() {
        return cajaRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CajaResponseDTO actualizar(String id, CajaUpdateRequestDTO request) {
        Caja cajaExistente = cajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caja no encontrada con ID: " + id));

        EstadoCaja estadoCaja = estadoCajaRepository.findById(request.getIdEstadoCaja())
                .orElseThrow(() -> new RuntimeException("El estado de caja con ID " + request.getIdEstadoCaja() + " no existe."));

        cajaExistente.setNombreCaja(request.getNombreCaja());
        cajaExistente.setNumero(request.getNumero());
        cajaExistente.setEstadoCaja(estadoCaja);

        return mapearAResponse(cajaRepository.save(cajaExistente));
    }


    private CajaResponseDTO mapearAResponse(Caja caja) {
        return CajaResponseDTO.builder()
                .idCaja(caja.getIdCaja())
                .nombreCaja(caja.getNombreCaja())
                .numero(caja.getNumero())
                .idEstadoCaja(caja.getEstadoCaja().getIdEstadoCaja())
                .estadoCaja(caja.getEstadoCaja().getEstadoCaja()) // Aplanado
                .build();
    }
}
package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.dto.request.EstadoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.EstadoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.EstadoCajaResponseDTO;
import pe.edu.unasam.app.entity.EstadoCaja;
import pe.edu.unasam.app.repository.EstadoCajaRepository;
import pe.edu.unasam.app.service.EstadoCajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EstadoCajaServiceImpl implements EstadoCajaService {

    private final EstadoCajaRepository estadoCajaRepository;

    @Override
    @Transactional
    public EstadoCajaResponseDTO crear(EstadoCajaRequestDTO request) {
        if (estadoCajaRepository.existsByEstadoCajaIgnoreCase(request.getEstadoCaja().trim())) {
            throw new RecursoDuplicadoExeption("El estado de caja '" + request.getEstadoCaja().trim() + "' ya existe.");
        }

        EstadoCaja estadoCaja = new EstadoCaja();
        estadoCaja.setEstadoCaja(request.getEstadoCaja().trim());

        EstadoCaja guardado = estadoCajaRepository.save(estadoCaja);
        return mapearAResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoCajaResponseDTO> listarTodos() {
        return estadoCajaRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EstadoCajaResponseDTO actualizar(Long id, EstadoCajaUpdateRequestDTO request) {
        EstadoCaja existente = estadoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Estado de caja no encontrado con ID: " + id));

        // Validar que no se duplique con otro estado existente
        estadoCajaRepository.findByEstadoCajaIgnoreCase(request.getEstadoCaja().trim())
                .ifPresent(estado -> {
                    if (!estado.getIdEstadoCaja().equals(id)) {
                        throw new RecursoDuplicadoExeption("Ya existe otro estado de caja con el nombre '" + request.getEstadoCaja().trim() + "'.");
                    }
                });

        existente.setEstadoCaja(request.getEstadoCaja().trim());
        EstadoCaja actualizado = estadoCajaRepository.save(existente);

        return mapearAResponse(actualizado);
    }

    // Mapper manual con Builder
    private EstadoCajaResponseDTO mapearAResponse(EstadoCaja estado) {
        return EstadoCajaResponseDTO.builder()
                .idEstadoCaja(estado.getIdEstadoCaja())
                .estadoCaja(estado.getEstadoCaja())
                .build();
    }
}
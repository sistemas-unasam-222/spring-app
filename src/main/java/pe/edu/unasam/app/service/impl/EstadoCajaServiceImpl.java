package pe.edu.unasam.app.service.impl;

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
        if (estadoCajaRepository.existsByEstadoCajaIgnoreCase(request.getEstadoCaja())) {
            throw new RuntimeException("El estado de caja '" + request.getEstadoCaja() + "' ya existe.");
        }

        EstadoCaja estadoCaja = new EstadoCaja();
        estadoCaja.setEstadoCaja(request.getEstadoCaja());

        EstadoCaja guardado = estadoCajaRepository.save(estadoCaja);
        return mapearAResponse(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public EstadoCajaResponseDTO obtenerPorId(Long id) {
        EstadoCaja estadoCaja = estadoCajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estado de caja no encontrado con ID: " + id));
        return mapearAResponse(estadoCaja);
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
                .orElseThrow(() -> new RuntimeException("Estado de caja no encontrado con ID: " + id));

        // Validar que no se duplique con otro estado existente
        estadoCajaRepository.findByEstadoCajaIgnoreCase(request.getEstadoCaja())
                .ifPresent(estado -> {
                    if (!estado.getIdEstadoCaja().equals(id)) {
                        throw new RuntimeException("Ya existe otro estado de caja con el nombre '" + request.getEstadoCaja() + "'.");
                    }
                });

        existente.setEstadoCaja(request.getEstadoCaja());
        EstadoCaja actualizado = estadoCajaRepository.save(existente);

        return mapearAResponse(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        EstadoCaja existente = estadoCajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estado de caja no encontrado con ID: " + id));

        // El RDBMS (PostgreSQL) bloqueará la eliminación si el estado está en uso por alguna Caja,
        // lanzando una DataIntegrityViolationException.
        estadoCajaRepository.delete(existente);
    }

    // Mapper manual con Builder
    private EstadoCajaResponseDTO mapearAResponse(EstadoCaja estado) {
        return EstadoCajaResponseDTO.builder()
                .idEstadoCaja(estado.getIdEstadoCaja())
                .estadoCaja(estado.getEstadoCaja())
                .build();
    }
}
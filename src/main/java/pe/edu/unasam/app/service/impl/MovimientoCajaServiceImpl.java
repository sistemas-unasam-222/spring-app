package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.config.UsuarioActual;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;

import pe.edu.unasam.app.dto.request.MovimientoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MovimientoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoCajaResponseDTO;
import pe.edu.unasam.app.entity.MovimientoCaja;
import pe.edu.unasam.app.entity.TurnoCaja;
import pe.edu.unasam.app.repository.MovimientoCajaRepository;
import pe.edu.unasam.app.repository.TurnoCajaRepository;
import pe.edu.unasam.app.service.MovimientoCajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovimientoCajaServiceImpl implements MovimientoCajaService {

    private final MovimientoCajaRepository movimientoCajaRepository;
    private final TurnoCajaRepository turnoCajaRepository;

    @Override
    @Transactional
    public MovimientoCajaResponseDTO crear(MovimientoCajaRequestDTO request) {
        // 1. Buscar el turno
        TurnoCaja turno = turnoCajaRepository.findById(request.getIdTurnoCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado con ID: " + request.getIdTurnoCaja()));

        // 2. Regla de Negocio: Validar que el turno esté ABIERTO
        if (turno.getCierre() != null) {
            throw new ReglaDeNegocioExeption("No se pueden registrar movimientos. El turno de caja ya se encuentra cerrado.");
        }

        // Cada uno trabaja en su propio turno; el dueño puede en cualquiera
        if (!UsuarioActual.esDueno()
                && !java.util.Objects.equals(turno.getColaborador().getIdtercero(), UsuarioActual.id())) {
            throw new ReglaDeNegocioExeption("Solo puedes registrar movimientos en tu propio turno de caja.");
        }

        // 3. Crear el movimiento
        MovimientoCaja movimiento = new MovimientoCaja();
        movimiento.setMonto(request.getMonto());
        movimiento.setMotivo(request.getMotivo());
        movimiento.setTurnoCaja(turno);

        return mapearAResponse(movimientoCajaRepository.save(movimiento));
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoCajaResponseDTO obtenerPorId(Long id) {
        MovimientoCaja movimiento = movimientoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Movimiento no encontrado con ID: " + id));
        return mapearAResponse(movimiento);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoCajaResponseDTO> listarTodos() {
        return movimientoCajaRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoCajaResponseDTO> listarPorTurno(Long idTurnoCaja) {
        return movimientoCajaRepository.findByTurnoCajaIdTurnoCaja(idTurnoCaja).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MovimientoCajaResponseDTO actualizar(Long id, MovimientoCajaUpdateRequestDTO request) {
        MovimientoCaja movimiento = movimientoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Movimiento no encontrado con ID: " + id));

        // Regla de Negocio: El turno debe seguir abierto para poder corregir un error de tipeo
        if (movimiento.getTurnoCaja().getCierre() != null) {
            throw new ReglaDeNegocioExeption("No se puede editar el motivo porque el turno de caja ya fue cerrado.");
        }
        if (!UsuarioActual.esDueno() && !java.util.Objects.equals(
                movimiento.getTurnoCaja().getColaborador().getIdtercero(), UsuarioActual.id())) {
            throw new ReglaDeNegocioExeption("Solo puedes editar movimientos de tu propio turno de caja.");
        }

        // Solo se modifica el motivo
        movimiento.setMotivo(request.getMotivo());

        return mapearAResponse(movimientoCajaRepository.save(movimiento));
    }

    private MovimientoCajaResponseDTO mapearAResponse(MovimientoCaja movimiento) {
        return MovimientoCajaResponseDTO.builder()
                .idMovimientoCaja(movimiento.getIdMovimientoCaja())
                .monto(movimiento.getMonto())
                .fecha(movimiento.getFecha())
                .motivo(movimiento.getMotivo())
                .idTurnoCaja(movimiento.getTurnoCaja().getIdTurnoCaja())
                .build();
    }
}
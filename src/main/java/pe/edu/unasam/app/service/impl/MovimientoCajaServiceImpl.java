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
import pe.edu.unasam.app.service.TurnoCajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovimientoCajaServiceImpl implements MovimientoCajaService {

    private final MovimientoCajaRepository movimientoCajaRepository;
    private final TurnoCajaRepository turnoCajaRepository;
    private final TurnoCajaService turnoCajaService;

    @Override
    @Transactional
    public MovimientoCajaResponseDTO crear(MovimientoCajaRequestDTO request) {
        // 1. Buscar el turno (bloqueado, igual que al vender: no se cuela un
        //    movimiento mientras se cierra la caja)
        TurnoCaja turno = turnoCajaRepository.bloquear(request.getIdTurnoCaja())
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

        // Un movimiento de 0 no mueve dinero; un egreso no puede sacar más
        // efectivo del que hay en el cajón (inicial + ventas en efectivo + movimientos)
        if (request.getMonto().signum() == 0)
            throw new ReglaDeNegocioExeption("El monto del movimiento no puede ser 0.");
        if (request.getMonto().signum() < 0) {
            BigDecimal enCaja = turnoCajaService.resumen(turno.getIdTurnoCaja()).getEsperadoEnCaja();
            if (enCaja.add(request.getMonto()).signum() < 0)
                throw new ReglaDeNegocioExeption("El egreso (" + request.getMonto().negate()
                        + ") supera el efectivo que hay en caja (" + enCaja + ").");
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
    public List<MovimientoCajaResponseDTO> listarTodos() {
        return movimientoCajaRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoCajaResponseDTO> listarPorTurno(Long idTurnoCaja) {
        TurnoCaja turno = turnoCajaRepository.findById(idTurnoCaja)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado con ID: " + idTurnoCaja));
        // Cada uno ve los movimientos de sus turnos; el dueño, los de cualquiera
        if (!UsuarioActual.esDueno()
                && !java.util.Objects.equals(turno.getColaborador().getIdtercero(), UsuarioActual.id()))
            throw new ReglaDeNegocioExeption("Solo puedes ver los movimientos de tus propios turnos de caja.");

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
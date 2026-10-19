package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;

import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResponseDTO;
import pe.edu.unasam.app.entity.Caja;
import pe.edu.unasam.app.entity.Colaboradores;
import pe.edu.unasam.app.entity.TurnoCaja;
import pe.edu.unasam.app.repository.CajaRepository;
import pe.edu.unasam.app.repository.ColaboradoresRepository;
import pe.edu.unasam.app.repository.TurnoCajaRepository;
import pe.edu.unasam.app.service.TurnoCajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TurnoCajaServiceImpl implements TurnoCajaService {

    private final TurnoCajaRepository turnoCajaRepository;
    private final CajaRepository cajaRepository;
    private final ColaboradoresRepository colaboradoresRepository;

    @Override
    @Transactional
    public TurnoCajaResponseDTO crear(TurnoCajaRequestDTO request) {
        // Regla de Negocio: No se puede abrir una caja que ya está abierta
        if (turnoCajaRepository.existsByCajaIdCajaAndCierreIsNull(request.getIdCaja())) {
            throw new ReglaDeNegocioExeption("La caja " + request.getIdCaja() + " ya tiene un turno abierto y no ha sido cerrada.");
        }

        Caja caja = cajaRepository.findById(request.getIdCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Caja no encontrada"));

        Colaboradores colaborador = colaboradoresRepository.findById(request.getIdColaborador())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Colaborador no encontrado"));

        TurnoCaja turno = new TurnoCaja();
        turno.setMontoInicial(request.getMontoInicial());
        turno.setCaja(caja);
        turno.setColaborador(colaborador);
        // 'apertura' se setea automáticamente con @PrePersist

        return mapearAResponse(turnoCajaRepository.save(turno));
    }

    @Override
    @Transactional(readOnly = true)
    public TurnoCajaResponseDTO obtenerPorId(Long id) {
        TurnoCaja turno = turnoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado"));
        return mapearAResponse(turno);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoCajaResponseDTO> listarTodos() {
        return turnoCajaRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TurnoCajaResponseDTO actualizar(Long id, TurnoCajaUpdateRequestDTO request) {
        TurnoCaja turnoExistente = turnoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado"));

        if (turnoExistente.getCierre() != null) {
            throw new ReglaDeNegocioExeption("Este turno de caja ya fue cerrado anteriormente.");
        }

        turnoExistente.setCierre(OffsetDateTime.now()); // Registramos el momento exacto del cierre
        turnoExistente.setMontoFinal(request.getMontoFinal());
        turnoExistente.setMontoFinalSistema(request.getMontoFinalSistema());
        turnoExistente.setDiferenciaArqueo(request.getDiferenciaArqueo());

        return mapearAResponse(turnoCajaRepository.save(turnoExistente));
    }


    private TurnoCajaResponseDTO mapearAResponse(TurnoCaja turno) {
        return TurnoCajaResponseDTO.builder()
                .idTurnoCaja(turno.getIdTurnoCaja())
                .apertura(turno.getApertura())
                .cierre(turno.getCierre())
                .montoInicial(turno.getMontoInicial())
                .montoFinal(turno.getMontoFinal())
                .montoFinalSistema(turno.getMontoFinalSistema())
                .diferenciaArqueo(turno.getDiferenciaArqueo())
                .idColaborador(turno.getColaborador().getIdtercero())
                .idCaja(turno.getCaja().getIdCaja())
                .nombreCaja(turno.getCaja().getNombreCaja())
                .build();
    }
}
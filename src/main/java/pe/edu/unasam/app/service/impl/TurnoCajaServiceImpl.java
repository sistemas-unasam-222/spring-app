package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.response.TotalesVentasTurno;
import pe.edu.unasam.app.config.UsuarioActual;
import java.math.RoundingMode;
import java.math.BigDecimal;
import pe.edu.unasam.app.repository.VentasRepository;
import pe.edu.unasam.app.repository.MovimientoCajaRepository;
import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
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
    private final VentasRepository ventasRepository;
    private final MovimientoCajaRepository movimientoCajaRepository;

    @Override
    @Transactional
    public TurnoCajaResponseDTO crear(TurnoCajaRequestDTO request) {
        // Regla de Negocio: No se puede abrir una caja que ya está abierta
        if (turnoCajaRepository.existsByCajaIdCajaAndCierreIsNull(request.getIdCaja())) {
            throw new ReglaDeNegocioExeption("La caja " + request.getIdCaja() + " ya tiene un turno abierto y no ha sido cerrada.");
        }

        Caja caja = cajaRepository.findById(request.getIdCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Caja no encontrada"));

        // El turno es de quien lo abre; solo el dueño puede abrirlo a nombre de otro
        Long idColaborador = UsuarioActual.esDueno() && request.getIdColaborador() != null
                ? request.getIdColaborador()
                : UsuarioActual.id();
        if (idColaborador == null)
            throw new ReglaDeNegocioExeption("No se pudo identificar al usuario que abre la caja.");

        if (turnoCajaRepository.existsByColaboradorIdterceroAndCierreIsNull(idColaborador))
            throw new ReglaDeNegocioExeption("Ya tienes un turno de caja abierto. Ciérralo antes de abrir otro.");

        Colaboradores colaborador = colaboradoresRepository.findById(idColaborador)
                .orElseThrow(() -> new ReglaDeNegocioExeption(
                        "Tu usuario no está registrado como colaborador: no puede abrir caja."));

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
        return turnoCajaRepository.listarConCaja().stream()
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

        // Cada uno trabaja en su propio turno; el dueño puede en cualquiera
        if (!UsuarioActual.esDueno()
                && !java.util.Objects.equals(turnoExistente.getColaborador().getIdtercero(), UsuarioActual.id())) {
            throw new ReglaDeNegocioExeption("Solo puedes cerrar tu propio turno de caja.");
        }

        // El monto del sistema lo calcula el backend (solo efectivo + movimientos)
        BigDecimal esperado = calcularResumen(turnoExistente).getEsperadoEnCaja();
        BigDecimal diferencia = request.getMontoFinal().subtract(esperado).setScale(2, RoundingMode.HALF_UP);
        String justificacion = request.getJustificacion() == null ? "" : request.getJustificacion().trim();

        if (diferencia.signum() != 0 && justificacion.isEmpty()) {
            throw new ReglaDeNegocioExeption("Hay una diferencia de " + diferencia
                    + " entre lo contado y lo esperado (" + esperado + "). Escribe la justificación para cerrar el turno.");
        }

        turnoExistente.setCierre(OffsetDateTime.now()); // Registramos el momento exacto del cierre
        turnoExistente.setMontoFinal(request.getMontoFinal());
        turnoExistente.setMontoFinalSistema(esperado);
        turnoExistente.setDiferenciaArqueo(diferencia);
        turnoExistente.setJustificacion(justificacion.isEmpty() ? null : justificacion);

        return mapearAResponse(turnoCajaRepository.save(turnoExistente));
    }


    @Override
    @Transactional(readOnly = true)
    public TurnoCajaResponseDTO miTurnoAbierto() {
        Long id = UsuarioActual.id();
        if (id == null) return null;
        return turnoCajaRepository.turnoAbiertoDe(id).map(this::mapearAResponse).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public TurnoCajaResumenDTO resumen(Long id) {
        TurnoCaja turno = turnoCajaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado"));
        return calcularResumen(turno);
    }

    private TurnoCajaResumenDTO calcularResumen(TurnoCaja turno) {
        Long id = turno.getIdTurnoCaja();
        BigDecimal inicial = turno.getMontoInicial() != null ? turno.getMontoInicial() : BigDecimal.ZERO;
        TotalesVentasTurno totales = ventasRepository.totalesDelTurno(id);
        BigDecimal efectivo = totales.efectivo();
        BigDecimal otros = totales.otrosMedios();
        BigDecimal movimientos = movimientoCajaRepository.sumarPorTurno(id);
        return TurnoCajaResumenDTO.builder()
                .idTurnoCaja(id)
                .montoInicial(inicial)
                .ventasEfectivo(efectivo)
                .ventasOtrosMedios(otros)
                .movimientosNeto(movimientos)
                .esperadoEnCaja(inicial.add(efectivo).add(movimientos).setScale(2, RoundingMode.HALF_UP))
                .build();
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
                .justificacion(turno.getJustificacion())
                .idColaborador(turno.getColaborador().getIdtercero())
                .idCaja(turno.getCaja().getIdCaja())
                .nombreCaja(turno.getCaja().getNombreCaja())
                .build();
    }
}
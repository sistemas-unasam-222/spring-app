package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.response.TotalesMovimientosTurno;
import pe.edu.unasam.app.dto.response.TotalesVentasTurno;
import pe.edu.unasam.app.dto.response.VentasPorMetodoPago;
import pe.edu.unasam.app.entity.Ventas;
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
import pe.edu.unasam.app.util.Estados;
import pe.edu.unasam.app.entity.Colaboradores;
import pe.edu.unasam.app.entity.TurnoCaja;
import pe.edu.unasam.app.repository.CajaRepository;
import pe.edu.unasam.app.repository.EstadoCajaRepository;
import pe.edu.unasam.app.repository.ColaboradoresRepository;
import pe.edu.unasam.app.repository.TurnoCajaRepository;
import pe.edu.unasam.app.service.TurnoCajaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.hibernate.Hibernate;
import pe.edu.unasam.app.dto.response.TurnoCajaHistorialDTO;
import pe.edu.unasam.app.dto.response.VentasPorTurno;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Terceros;

@Service
@RequiredArgsConstructor
public class TurnoCajaServiceImpl implements TurnoCajaService {

    private static final ZoneId ZONA_NEGOCIO = ZoneId.of("America/Lima");

    private final TurnoCajaRepository turnoCajaRepository;
    private final CajaRepository cajaRepository;
    private final ColaboradoresRepository colaboradoresRepository;
    private final VentasRepository ventasRepository;
    private final MovimientoCajaRepository movimientoCajaRepository;
    private final EstadoCajaRepository estadoCajaRepository;

    // La caja muestra si está en uso: "Activo" mientras tiene un turno abierto
    // y "Cerrado" al cerrarlo (nombres del catálogo Estado de caja)
    private static final String ESTADO_CAJA_ABIERTA = "Activo";
    private static final String ESTADO_CAJA_CERRADA = "Cerrado";

    // Si el estado no existe en el catálogo, la caja queda como estaba
    private void marcarEstadoCaja(Caja caja, String estado) {
        estadoCajaRepository.findByEstadoCajaIgnoreCase(estado).ifPresent(caja::setEstadoCaja);
    }

    // Corrige cajas cuyo estado no coincide con sus turnos (por ejemplo, un
    // turno abierto antes de que el estado se actualizara solo): con turno
    // abierto -> "Activo"; "Activo" sin turno abierto -> "Cerrado". Los
    // estados Inactiva/Mantenimiento no se tocan.
    @Override
    @Transactional
    public void sincronizarEstadoCajas() {
        for (Caja caja : cajaRepository.findAll()) {
            String actual = caja.getEstadoCaja() != null ? caja.getEstadoCaja().getEstadoCaja() : "";
            boolean conTurnoAbierto = turnoCajaRepository.existsByCajaIdCajaAndCierreIsNull(caja.getIdCaja());
            if (conTurnoAbierto && !ESTADO_CAJA_ABIERTA.equalsIgnoreCase(actual)) {
                marcarEstadoCaja(caja, ESTADO_CAJA_ABIERTA);
            } else if (!conTurnoAbierto && ESTADO_CAJA_ABIERTA.equalsIgnoreCase(actual)) {
                marcarEstadoCaja(caja, ESTADO_CAJA_CERRADA);
            }
        }
    }

    @Override
    @Transactional
    public TurnoCajaResponseDTO crear(TurnoCajaRequestDTO request) {
        // Regla de Negocio: No se puede abrir una caja que ya está abierta
        if (turnoCajaRepository.existsByCajaIdCajaAndCierreIsNull(request.getIdCaja())) {
            throw new ReglaDeNegocioExeption("La caja " + request.getIdCaja() + " ya tiene un turno abierto y no ha sido cerrada.");
        }

        Caja caja = cajaRepository.findById(request.getIdCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Caja no encontrada"));
        String estadoCaja = caja.getEstadoCaja() != null ? caja.getEstadoCaja().getEstadoCaja() : null;
        if (Estados.cajaNoDisponible(estadoCaja))
            throw new ReglaDeNegocioExeption("La caja " + caja.getNombreCaja() + " está en estado '" + estadoCaja
                    + "' y no se puede abrir. Cambia su estado en Cajas.");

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
        marcarEstadoCaja(caja, ESTADO_CAJA_ABIERTA);
        turno.setColaborador(colaborador);
        // 'apertura' se setea automáticamente con @PrePersist

        return mapearAResponse(turnoCajaRepository.save(turno));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TurnoCajaHistorialDTO> historial(LocalDate desde, LocalDate hasta) {
        if (desde.isAfter(hasta))
            throw new ReglaDeNegocioExeption("La fecha inicial no puede ser posterior a la final.");

        // Días completos en hora de Perú: desde las 00:00 de 'desde' hasta las 00:00 del día siguiente a 'hasta'
        OffsetDateTime inicio = desde.atStartOfDay(ZONA_NEGOCIO).toOffsetDateTime();
        OffsetDateTime fin = hasta.plusDays(1).atStartOfDay(ZONA_NEGOCIO).toOffsetDateTime();
        // El dueño ve todos los cierres; los demás, solo los suyos
        Long idColaborador = UsuarioActual.esDueno() ? null : UsuarioActual.id();
        if (!UsuarioActual.esDueno() && idColaborador == null) return List.of();

        List<TurnoCaja> turnos = turnoCajaRepository.cerradosEntre(inicio, fin, idColaborador);
        if (turnos.isEmpty()) return List.of();

        // Ventas de todos los turnos (y las anuladas tras el cierre) en dos consultas
        List<Long> ids = turnos.stream().map(TurnoCaja::getIdTurnoCaja).toList();
        Map<Long, VentasPorTurno> ventas = ventasRepository.ventasDeTurnos(ids).stream()
                .collect(Collectors.toMap(VentasPorTurno::idTurnoCaja, v -> v));
        Map<Long, VentasPorTurno> anuladasDespues = ventasRepository.anuladasDespuesDelCierre(ids).stream()
                .collect(Collectors.toMap(VentasPorTurno::idTurnoCaja, v -> v));

        return turnos.stream().map(t -> {
            VentasPorTurno v = ventas.get(t.getIdTurnoCaja());
            VentasPorTurno anuladas = anuladasDespues.get(t.getIdTurnoCaja());
            return TurnoCajaHistorialDTO.builder()
                    .idTurnoCaja(t.getIdTurnoCaja())
                    .apertura(t.getApertura())
                    .cierre(t.getCierre())
                    .idCaja(t.getCaja().getIdCaja())
                    .nombreCaja(t.getCaja().getNombreCaja())
                    .idColaborador(t.getColaborador().getIdtercero())
                    .responsable(nombreDe(t.getColaborador()))
                    .montoInicial(t.getMontoInicial())
                    .totalVendido(v == null ? BigDecimal.ZERO : v.total())
                    .cantidadVentas(v == null ? 0L : v.cantidad())
                    .esperadoEnCaja(t.getMontoFinalSistema())
                    .montoContado(t.getMontoFinal())
                    .diferencia(t.getDiferenciaArqueo())
                    .justificacion(t.getJustificacion())
                    .anuladasDespuesDelCierre(anuladas == null ? 0L : anuladas.cantidad())
                    .montoAnuladoDespuesDelCierre(anuladas == null ? BigDecimal.ZERO : anuladas.total())
                    .build();
        }).toList();
    }

    private static String nombreDe(Colaboradores colaborador) {
        Terceros tercero = (Terceros) Hibernate.unproxy(colaborador.getTercero());
        if (tercero instanceof Personas p) return p.getNombres() + " " + p.getApellidoPa();
        if (tercero instanceof Empresas e) return e.getRazonSocial();
        return "";
    }

    @Override
    @Transactional
    public TurnoCajaResponseDTO actualizar(Long id, TurnoCajaUpdateRequestDTO request) {
        // Bloqueado: espera a que terminen las ventas/movimientos en curso y,
        // mientras se cierra, no entra ninguno nuevo (el esperado no cambia)
        TurnoCaja turnoExistente = turnoCajaRepository.bloquear(id)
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
        marcarEstadoCaja(turnoExistente.getCaja(), ESTADO_CAJA_CERRADA);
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
        // Cada uno ve el resumen de sus turnos; el dueño, el de cualquiera
        if (!UsuarioActual.esDueno()
                && !java.util.Objects.equals(turno.getColaborador().getIdtercero(), UsuarioActual.id())) {
            throw new ReglaDeNegocioExeption("Solo puedes ver el resumen de tus propios turnos de caja.");
        }
        return calcularResumen(turno);
    }

    private TurnoCajaResumenDTO calcularResumen(TurnoCaja turno) {
        Long id = turno.getIdTurnoCaja();
        BigDecimal inicial = turno.getMontoInicial() != null ? turno.getMontoInicial() : BigDecimal.ZERO;
        TotalesVentasTurno totales = ventasRepository.totalesDelTurno(id);
        BigDecimal efectivo = totales.efectivo();
        BigDecimal otros = totales.otrosMedios();
        TotalesMovimientosTurno movs = movimientoCajaRepository.totalesDelTurno(id);
        BigDecimal movimientos = movs.ingresos().subtract(movs.egresos());
        List<VentasPorMetodoPago> porMetodo = ventasRepository.ventasPorMetodoDelTurno(id);
        long cantidad = porMetodo.stream().mapToLong(VentasPorMetodoPago::cantidad).sum();
        return TurnoCajaResumenDTO.builder()
                .idTurnoCaja(id)
                .montoInicial(inicial)
                .ventasEfectivo(efectivo)
                .ventasOtrosMedios(otros)
                .movimientosNeto(movimientos)
                .esperadoEnCaja(inicial.add(efectivo).add(movimientos).setScale(2, RoundingMode.HALF_UP))
                .totalVentas(efectivo.add(otros))
                .cantidadVentas(cantidad)
                .ventasAnuladas(ventasRepository.countByTurnoCaja_IdTurnoCajaAndEstado(id, Ventas.ANULADA))
                .otrosIngresos(movs.ingresos())
                .otrosEgresos(movs.egresos())
                .ventasPorMetodo(porMetodo)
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
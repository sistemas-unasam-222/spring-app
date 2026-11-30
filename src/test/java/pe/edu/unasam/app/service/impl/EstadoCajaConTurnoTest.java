package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TotalesMovimientosTurno;
import pe.edu.unasam.app.dto.response.TotalesVentasTurno;
import pe.edu.unasam.app.entity.Caja;
import pe.edu.unasam.app.entity.Colaboradores;
import pe.edu.unasam.app.entity.EstadoCaja;
import pe.edu.unasam.app.entity.TurnoCaja;
import pe.edu.unasam.app.repository.CajaRepository;
import pe.edu.unasam.app.repository.ColaboradoresRepository;
import pe.edu.unasam.app.repository.EstadoCajaRepository;
import pe.edu.unasam.app.repository.MovimientoCajaRepository;
import pe.edu.unasam.app.repository.TurnoCajaRepository;
import pe.edu.unasam.app.repository.VentasRepository;

/**
 * La caja pasa a "Activo" al abrir un turno y vuelve a "Cerrado" al cerrarlo.
 * Prueba unitaria, sin base de datos.
 */
class EstadoCajaConTurnoTest {

    private final TurnoCajaRepository turnos = mock(TurnoCajaRepository.class);
    private final CajaRepository cajas = mock(CajaRepository.class);
    private final ColaboradoresRepository colaboradores = mock(ColaboradoresRepository.class);
    private final VentasRepository ventas = mock(VentasRepository.class);
    private final MovimientoCajaRepository movimientos = mock(MovimientoCajaRepository.class);
    private final EstadoCajaRepository estados = mock(EstadoCajaRepository.class);
    private final TurnoCajaServiceImpl servicio =
            new TurnoCajaServiceImpl(turnos, cajas, colaboradores, ventas, movimientos, estados);

    private final EstadoCaja cerrado = EstadoCaja.builder().idEstadoCaja(1L).estadoCaja("Cerrado").build();
    private final EstadoCaja activo = EstadoCaja.builder().idEstadoCaja(4L).estadoCaja("Activo").build();
    private final Caja caja = Caja.builder().idCaja("CAJA01").nombreCaja("Caja Principal").estadoCaja(cerrado).build();
    private final Colaboradores colaborador = Colaboradores.builder().idtercero(41L).build();

    @BeforeEach
    void sesionDelDueno() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "HS256").claim("rol", "DUENO").claim("idtercero", 41L)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        when(estados.findByEstadoCajaIgnoreCase("Activo")).thenReturn(Optional.of(activo));
        when(estados.findByEstadoCajaIgnoreCase("Cerrado")).thenReturn(Optional.of(cerrado));
        when(turnos.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void alAbrirTurnoLaCajaQuedaActiva() {
        when(turnos.existsByCajaIdCajaAndCierreIsNull(anyString())).thenReturn(false);
        when(turnos.existsByColaboradorIdterceroAndCierreIsNull(anyLong())).thenReturn(false);
        when(cajas.findById("CAJA01")).thenReturn(Optional.of(caja));
        when(colaboradores.findById(41L)).thenReturn(Optional.of(colaborador));

        TurnoCajaRequestDTO request = new TurnoCajaRequestDTO();
        request.setIdCaja("CAJA01");
        request.setMontoInicial(new BigDecimal("100.00"));
        servicio.crear(request);

        assertEquals("Activo", caja.getEstadoCaja().getEstadoCaja());
    }

    @Test
    void alArrancarSeCorrigenLasCajasQueNoCoincidenConSusTurnos() {
        // CAJA01: turno abierto desde antes del cambio pero dice "Cerrado"
        // CAJA02: dice "Activo" pero no tiene turno abierto
        // CAJA03: en mantenimiento, no se toca
        Caja caja2 = Caja.builder().idCaja("CAJA02").estadoCaja(activo).build();
        EstadoCaja mantenimiento = EstadoCaja.builder().idEstadoCaja(3L).estadoCaja("Mantenimiento").build();
        Caja caja3 = Caja.builder().idCaja("CAJA03").estadoCaja(mantenimiento).build();
        when(cajas.findAll()).thenReturn(java.util.List.of(caja, caja2, caja3));
        when(turnos.existsByCajaIdCajaAndCierreIsNull("CAJA01")).thenReturn(true);
        when(turnos.existsByCajaIdCajaAndCierreIsNull("CAJA02")).thenReturn(false);
        when(turnos.existsByCajaIdCajaAndCierreIsNull("CAJA03")).thenReturn(false);

        servicio.sincronizarEstadoCajas();

        assertEquals("Activo", caja.getEstadoCaja().getEstadoCaja());
        assertEquals("Cerrado", caja2.getEstadoCaja().getEstadoCaja());
        assertEquals("Mantenimiento", caja3.getEstadoCaja().getEstadoCaja());
    }

    @Test
    void alCerrarTurnoLaCajaVuelveACerrado() {
        caja.setEstadoCaja(activo);
        TurnoCaja turno = TurnoCaja.builder().idTurnoCaja(42L).caja(caja).colaborador(colaborador)
                .montoInicial(new BigDecimal("100.00")).apertura(OffsetDateTime.now()).build();
        when(turnos.bloquear(42L)).thenReturn(Optional.of(turno));
        when(ventas.totalesDelTurno(42L)).thenReturn(new TotalesVentasTurno(BigDecimal.ZERO, BigDecimal.ZERO));
        when(movimientos.totalesDelTurno(42L)).thenReturn(new TotalesMovimientosTurno(BigDecimal.ZERO, BigDecimal.ZERO));
        when(ventas.ventasPorMetodoDelTurno(42L)).thenReturn(java.util.List.of());

        TurnoCajaUpdateRequestDTO request = new TurnoCajaUpdateRequestDTO();
        request.setMontoFinal(new BigDecimal("100.00"));
        servicio.actualizar(42L, request);

        assertEquals("Cerrado", caja.getEstadoCaja().getEstadoCaja());
    }
}

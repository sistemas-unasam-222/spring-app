package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import pe.edu.unasam.app.dto.request.MovimientoCajaRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
import pe.edu.unasam.app.entity.MovimientoCaja;
import pe.edu.unasam.app.entity.TurnoCaja;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.MovimientoCajaRepository;
import pe.edu.unasam.app.repository.TurnoCajaRepository;
import pe.edu.unasam.app.service.TurnoCajaService;

/**
 * Movimientos de caja: no se acepta monto 0 ni un egreso mayor que el
 * efectivo que hay en el cajón. Prueba unitaria, sin base de datos.
 */
class MovimientoCajaReglasTest {

    private final MovimientoCajaRepository movimientos = mock(MovimientoCajaRepository.class);
    private final TurnoCajaRepository turnos = mock(TurnoCajaRepository.class);
    private final TurnoCajaService turnoCajaService = mock(TurnoCajaService.class);
    private final MovimientoCajaServiceImpl servicio =
            new MovimientoCajaServiceImpl(movimientos, turnos, turnoCajaService);

    @BeforeEach
    void turnoAbiertoConCienEnCaja() {
        // Sesión de un dueño (puede registrar en cualquier turno)
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "HS256").claim("rol", "DUENO").claim("idtercero", 1L)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));

        when(turnos.findById(1L)).thenReturn(Optional.of(TurnoCaja.builder().idTurnoCaja(1L).build()));
        when(turnoCajaService.resumen(1L))
                .thenReturn(TurnoCajaResumenDTO.builder().esperadoEnCaja(new BigDecimal("100.00")).build());
        when(movimientos.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @AfterEach
    void limpiarSesion() {
        SecurityContextHolder.clearContext();
    }

    private static MovimientoCajaRequestDTO movimiento(String monto) {
        return MovimientoCajaRequestDTO.builder().monto(new BigDecimal(monto)).motivo("prueba").idTurnoCaja(1L).build();
    }

    @Test
    void montoCeroSeRechaza() {
        assertThrows(ReglaDeNegocioExeption.class, () -> servicio.crear(movimiento("0")));
        verify(movimientos, never()).save(any(MovimientoCaja.class));
    }

    @Test
    void egresoMayorQueLaCajaSeRechaza() {
        assertThrows(ReglaDeNegocioExeption.class, () -> servicio.crear(movimiento("-100.01")));
        verify(movimientos, never()).save(any(MovimientoCaja.class));
    }

    @Test
    void egresoHastaLoQueHayEnCajaEIngresosSePermiten() {
        assertDoesNotThrow(() -> servicio.crear(movimiento("-100.00")));
        assertDoesNotThrow(() -> servicio.crear(movimiento("50")));
    }
}

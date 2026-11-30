package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Un turno ya cerrado, para el historial de caja: quién lo tuvo, cuánto se
 * vendió y cómo terminó el arqueo (esperado, contado y diferencia).
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TurnoCajaHistorialDTO {
    private Long idTurnoCaja;
    private OffsetDateTime apertura;
    private OffsetDateTime cierre;
    private String idCaja;
    private String nombreCaja;
    private Long idColaborador;
    private String responsable;
    private BigDecimal montoInicial;
    private BigDecimal totalVendido;
    private Long cantidadVentas;
    private BigDecimal esperadoEnCaja;
    private BigDecimal montoContado;
    private BigDecimal diferencia;
    private String justificacion;
    // Ventas que el dueño anuló después del cierre: el cierre guardado no
    // cambia, pero el cuadre recalculado ya no las cuenta
    private Long anuladasDespuesDelCierre;
    private BigDecimal montoAnuladoDespuesDelCierre;
}

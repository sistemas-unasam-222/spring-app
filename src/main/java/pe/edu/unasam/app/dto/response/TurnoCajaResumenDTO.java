package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Resumen para el arqueo de un turno. Lo que debe haber físicamente en el
 * cajón es: monto inicial + ventas en EFECTIVO + movimientos manuales
 * (ingresos suman, egresos restan). Las ventas con Yape/Plin/transferencia
 * se informan aparte porque no entran al cajón.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TurnoCajaResumenDTO {
    private Long idTurnoCaja;
    private BigDecimal montoInicial;
    private BigDecimal ventasEfectivo;
    private BigDecimal ventasOtrosMedios;
    private BigDecimal movimientosNeto;
    private BigDecimal esperadoEnCaja;
}

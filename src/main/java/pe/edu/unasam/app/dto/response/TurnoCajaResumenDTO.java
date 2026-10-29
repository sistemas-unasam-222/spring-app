package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen para el arqueo de un turno. Lo que debe haber físicamente en el
 * cajón es: monto inicial + ventas en EFECTIVO + movimientos manuales
 * (ingresos suman, egresos restan). Las ventas con Yape/Plin/transferencia
 * se informan aparte porque no entran al cajón.
 *
 * Para el cuadre también trae el total vendido, las ventas por método de
 * pago y los ingresos/egresos manuales por separado.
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
    private BigDecimal totalVentas;
    private Long cantidadVentas;
    private Long ventasAnuladas;
    private BigDecimal otrosIngresos;
    private BigDecimal otrosEgresos;
    private List<VentasPorMetodoPago> ventasPorMetodo;
}

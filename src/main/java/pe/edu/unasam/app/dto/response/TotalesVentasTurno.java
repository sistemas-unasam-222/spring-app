package pe.edu.unasam.app.dto.response;

import java.math.BigDecimal;

/**
 * Totales de ventas emitidas de un turno, calculados en una sola consulta:
 * en efectivo (entra al cajón) y con otros medios (Yape, Plin, transferencia).
 */
public record TotalesVentasTurno(BigDecimal efectivo, BigDecimal otrosMedios) {
}

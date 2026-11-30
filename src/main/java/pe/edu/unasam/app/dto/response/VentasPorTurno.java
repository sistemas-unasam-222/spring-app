package pe.edu.unasam.app.dto.response;

import java.math.BigDecimal;

/**
 * Ventas emitidas de un turno: cuántas fueron y cuánto suman. Se calcula para
 * varios turnos en una sola consulta (historial de caja).
 */
public record VentasPorTurno(Long idTurnoCaja, Long cantidad, BigDecimal total) {
}

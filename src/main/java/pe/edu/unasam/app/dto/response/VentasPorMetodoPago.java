package pe.edu.unasam.app.dto.response;

import java.math.BigDecimal;

/**
 * Ventas emitidas de un turno con un método de pago (Efectivo, Yape, Visa...):
 * cuántas fueron y cuánto suman. Sirve para cuadrar cada medio en el cierre.
 */
public record VentasPorMetodoPago(String metodoPago, Long cantidad, BigDecimal total) {
}

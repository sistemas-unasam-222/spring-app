package pe.edu.unasam.app.dto.response;

import java.math.BigDecimal;

/**
 * Movimientos manuales de un turno en una sola consulta: ingresos (montos
 * positivos) y egresos (negativos, devueltos como valor positivo).
 */
public record TotalesMovimientosTurno(BigDecimal ingresos, BigDecimal egresos) {
}

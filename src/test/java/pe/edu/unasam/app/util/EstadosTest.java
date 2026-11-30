package pe.edu.unasam.app.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Nombres de estado tal como pueden estar en la base (con tildes, mayúsculas
 * o erratas: hoy el estado de producto dice "Dehabilitado").
 */
class EstadosTest {

    @Test
    void productoDeshabilitadoAunqueTengaErratas() {
        assertTrue(Estados.productoDeshabilitado("Dehabilitado"));
        assertTrue(Estados.productoDeshabilitado("Deshabilitado"));
        assertTrue(Estados.productoDeshabilitado("  DESHABILITADO "));
        assertTrue(Estados.productoDeshabilitado("Inactivo"));
        assertFalse(Estados.productoDeshabilitado("Disponible"));
        assertFalse(Estados.productoDeshabilitado("Agotado"));
        assertFalse(Estados.productoDeshabilitado(null));
    }

    @Test
    void cajaSoloSeBloqueaSiEstaInactivaOEnMantenimiento() {
        assertTrue(Estados.cajaNoDisponible("Inactiva"));
        assertTrue(Estados.cajaNoDisponible("Mantenimiento"));
        assertFalse(Estados.cajaNoDisponible("Cerrado"));
        assertFalse(Estados.cajaNoDisponible("cerrada"));
        assertFalse(Estados.cajaNoDisponible("Activo"));
        assertFalse(Estados.cajaNoDisponible(null));
    }
}

package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.repository.ProductosRepository;

/**
 * El estado del producto sigue a su stock. Prueba unitaria, sin base de datos.
 */
class EstadoPorStockTest {

    private final EstadoProductoRepository estados = mock(EstadoProductoRepository.class);
    private final EstadoPorStock estadoPorStock = new EstadoPorStock(estados, mock(ProductosRepository.class));

    private final EstadoProducto disponible = new EstadoProducto(1, "Disponible");
    private final EstadoProducto deshabilitado = new EstadoProducto(2, "Dehabilitado");
    private final EstadoProducto agotado = new EstadoProducto(3, "Agotado");

    @BeforeEach
    void catalogo() {
        when(estados.findByEstadoProductoIgnoreCase("Agotado")).thenReturn(Optional.of(agotado));
        when(estados.findByEstadoProductoIgnoreCase("Disponible")).thenReturn(Optional.of(disponible));
    }

    private static Productos producto(int stock, EstadoProducto estado) {
        return Productos.builder().idproducto("P0001").stockActual(stock).estadoProducto(estado).build();
    }

    @Test
    void sinStockPasaAAgotado() {
        Productos p = producto(0, disponible);
        estadoPorStock.actualizar(p);
        assertEquals("Agotado", p.getEstadoProducto().getEstadoProducto());
    }

    @Test
    void siVuelveATenerStockPasaADisponible() {
        Productos p = producto(5, agotado);
        estadoPorStock.actualizar(p);
        assertEquals("Disponible", p.getEstadoProducto().getEstadoProducto());
    }

    @Test
    void conStockSigueDisponible() {
        Productos p = producto(8, disponible);
        estadoPorStock.actualizar(p);
        assertEquals("Disponible", p.getEstadoProducto().getEstadoProducto());
    }

    @Test
    void unProductoDeshabilitadoNoSeToca() {
        Productos p = producto(0, deshabilitado);
        estadoPorStock.actualizar(p);
        assertEquals("Dehabilitado", p.getEstadoProducto().getEstadoProducto());
    }
}

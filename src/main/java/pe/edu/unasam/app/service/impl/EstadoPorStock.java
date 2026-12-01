package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.util.Estados;

/**
 * El estado del producto sigue a su stock: sin unidades -> "Agotado"; si
 * vuelve a tener (compra, ajuste o venta anulada) y estaba "Agotado" ->
 * "Disponible". Un producto deshabilitado no se toca: lo decide el dueño.
 * Usa los nombres del catálogo Estado de producto; si alguno no existe, el
 * producto queda como estaba.
 */
@Component
@RequiredArgsConstructor
public class EstadoPorStock {

    static final String AGOTADO = "Agotado";
    static final String DISPONIBLE = "Disponible";

    private final EstadoProductoRepository estadoProductoRepository;
    private final ProductosRepository productosRepository;

    // Se llama después de cambiar el stock (el producto ya está en la transacción)
    public void actualizar(Productos producto) {
        String actual = producto.getEstadoProducto() != null ? producto.getEstadoProducto().getEstadoProducto() : "";
        if (Estados.productoDeshabilitado(actual)) return;

        int stock = producto.getStockActual() == null ? 0 : producto.getStockActual();
        if (stock <= 0 && !AGOTADO.equalsIgnoreCase(actual)) {
            estado(AGOTADO).ifPresent(producto::setEstadoProducto);
        } else if (stock > 0 && AGOTADO.equalsIgnoreCase(actual)) {
            estado(DISPONIBLE).ifPresent(producto::setEstadoProducto);
        }
    }

    // Al arrancar: corrige los productos cuyo estado no coincide con su stock
    // (por ejemplo, vendidos hasta 0 antes de este cambio)
    @Transactional
    public void sincronizarTodos() {
        productosRepository.findAll().forEach(this::actualizar);
    }

    private java.util.Optional<EstadoProducto> estado(String nombre) {
        return estadoProductoRepository.findByEstadoProductoIgnoreCase(nombre);
    }
}

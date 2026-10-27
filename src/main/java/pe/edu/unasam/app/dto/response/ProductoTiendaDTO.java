package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.math.BigDecimal;

/**
 * Producto tal como lo ve la tienda pública (sin sesión). A propósito NO
 * incluye datos internos del negocio: precio de compra, stock mínimo ni
 * alertas de reposición. El stock se envía para marcar "Agotado" y no
 * permitir más unidades de las disponibles en el carrito.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoTiendaDTO {
    private String idproducto;
    private String nombreProducto;
    private String imagen;              // enlace a la foto (null = sin foto)
    private BigDecimal precioVenta;
    private Integer stockActual;
    private String categoriaProducto;
    private String calidadProducto;
    private String estadoProducto;
}

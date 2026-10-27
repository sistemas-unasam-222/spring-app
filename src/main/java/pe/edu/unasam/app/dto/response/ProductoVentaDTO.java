package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.math.BigDecimal;

/**
 * Producto para el personal que vende (cajero y vendedor): lo necesario para
 * vender y atender consultas. A propósito NO incluye el precio de compra ni
 * el stock mínimo (datos internos del dueño); solo indica si hay que reponer.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoVentaDTO {
    private String idproducto;
    private String nombreProducto;
    private String imagen;              // enlace a la foto (null = sin foto)
    private BigDecimal precioVenta;
    private Integer stockActual;
    private String categoriaProducto;
    private String calidadProducto;
    private String estadoProducto;
    private Boolean necesitaReposicion;
}

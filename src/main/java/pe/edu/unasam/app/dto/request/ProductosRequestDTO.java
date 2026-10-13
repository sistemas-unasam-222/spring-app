package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProductosRequestDTO {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100)
    private String nombreProducto;

    @NotNull @PositiveOrZero(message = "El precio de compra no puede ser negativo")
    private BigDecimal precioCompra;

    @NotNull @Positive(message = "El precio de venta debe ser mayor a cero")
    private BigDecimal precioVenta;

    @NotNull @PositiveOrZero(message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    @Builder.Default
    private Integer stockActual = 0;

    @NotNull @Positive
    private Integer idCategoriaProducto;

    @NotNull @Positive
    private Integer idEstadoProducto;

    @NotNull @Positive
    private Integer idCalidadProducto;
}


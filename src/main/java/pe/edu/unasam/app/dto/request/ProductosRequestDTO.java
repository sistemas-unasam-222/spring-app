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

    // 🔑 CAMBIO: ahora el cliente provee el ID
    @NotBlank(message = "El ID del producto es obligatorio")
    @Size(min = 1, max = 8, message = "El ID debe tener entre 1 y 8 caracteres")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Solo mayúsculas y números")
    private String idproducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100)
    private String nombreProducto;

    @NotNull @PositiveOrZero
    private BigDecimal precioCompra;

    @NotNull @Positive
    private BigDecimal precioVenta;

    @NotNull @PositiveOrZero
    private Integer stockMinimo;

    @Builder.Default
    @PositiveOrZero(message = "El stock inicial no puede ser negativo")
    private Integer stockActual = 0;

    @NotNull @Positive
    private Integer idCategoriaProducto;

    @NotNull @Positive
    private Integer idEstadoProducto;

    @NotNull @Positive
    private Integer idCalidadProducto;
}


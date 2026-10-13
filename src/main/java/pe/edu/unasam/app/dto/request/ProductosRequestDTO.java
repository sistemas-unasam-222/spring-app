package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductosRequestDTO {

    // Ahora el ID viene desde React (ej. un código de barras leído por pistola)
    @NotBlank(message = "El código del producto es obligatorio")
    @Size(max = 8, message = "El código de producto no puede exceder los 8 caracteres")
    private String idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    private String nombreProducto;

    @NotNull(message = "El precio de compra es obligatorio")
    @DecimalMin(value = "0.0", inclusive = true, message = "El precio de compra no puede ser negativo")
    private BigDecimal precioCompra;

    @NotNull(message = "El precio de venta es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio de venta debe ser mayor a cero")
    private BigDecimal precioVenta;

    @NotNull(message = "El stock actual es obligatorio")
    @Min(value = 0, message = "El stock actual no puede ser negativo")
    private Integer stockActual;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    // Solo pedimos las llaves foráneas para las relaciones
    @NotNull(message = "La categoría del producto es obligatoria")
    private Long idCategoriaProducto;

    @NotNull(message = "El estado del producto es obligatorio")
    private Long idEstadoProducto;

    @NotNull(message = "La calidad del producto es obligatoria")
    private Long idCalidadProducto;
}
package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleVentaRequestDTO {

    @NotBlank(message = "El ID del producto es obligatorio")
    @Size(max = 8, message = "El ID del producto no puede superar los 8 caracteres")
    private String idProducto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad mínima de venta es 1")
    private Integer cantidad;
}
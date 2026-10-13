package pe.edu.unasam.app.dto.request;



import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleCompraRequestDTO {

    // 🔑 CAMBIO: String
    @NotBlank(message = "El ID del producto es obligatorio")
    @Size(max = 8)
    private String idProducto;

    @NotNull @Positive
    private Integer cantidad;

    @NotNull @Positive
    private BigDecimal precioUnitario;
}

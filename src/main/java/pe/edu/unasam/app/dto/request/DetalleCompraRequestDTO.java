package pe.edu.unasam.app.dto.request;



import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleCompraRequestDTO {

    @NotNull @Positive
    private Long idProducto;

    @NotNull @Positive
    private Integer cantidad;

    @NotNull @Positive
    private java.math.BigDecimal precioUnitario;
}

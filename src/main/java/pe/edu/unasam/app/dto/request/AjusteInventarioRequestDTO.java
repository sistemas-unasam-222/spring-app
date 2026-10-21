package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Ajuste manual de stock (solo el dueño). AJUSTE: corrige el stock tras un
 * conteo (cantidad positiva o negativa). MERMA: producto dañado, vencido o
 * perdido (siempre resta; se acepta la cantidad en positivo).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AjusteInventarioRequestDTO {
    @NotBlank(message = "El producto es obligatorio")
    @Size(max = 8)
    private String idProducto;

    @NotNull(message = "La cantidad es obligatoria")
    private Integer cantidad;

    @NotBlank(message = "El tipo es obligatorio")
    @Pattern(regexp = "AJUSTE|MERMA", message = "El tipo debe ser AJUSTE o MERMA")
    private String tipo;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(max = 255)
    private String motivo;
}

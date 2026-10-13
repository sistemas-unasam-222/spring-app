package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class MovimientoCajaRequestDTO {

    @NotNull(message = "El monto es obligatorio (puede ser negativo para egresos o positivo para ingresos)")
    private BigDecimal monto;

    @NotBlank(message = "El motivo es obligatorio")
    private String motivo;

    @NotNull(message = "El ID del turno de caja es obligatorio")
    private Long idTurnoCaja;
}
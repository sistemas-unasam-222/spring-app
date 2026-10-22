package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.DecimalMin;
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
public class TurnoCajaRequestDTO {

    @NotNull(message = "El monto inicial es obligatorio")
    @DecimalMin(value = "0.00", message = "El monto inicial no puede ser negativo")
    private BigDecimal montoInicial;

    // Opcional: el turno se abre a nombre del usuario que inició sesión.
    // Solo el dueño puede indicar otro colaborador.
    private Long idColaborador;

    @NotBlank(message = "El ID de la caja es obligatorio")
    private String idCaja;
}
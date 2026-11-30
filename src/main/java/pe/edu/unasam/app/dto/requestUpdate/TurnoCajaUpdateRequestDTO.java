package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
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
public class TurnoCajaUpdateRequestDTO {

    @NotNull(message = "El monto final físico es obligatorio")
    @DecimalMin(value = "0.00", message = "El monto contado no puede ser negativo")
    private BigDecimal montoFinal;

    // Ya no se confía en lo que envía el front: el backend calcula el monto
    // del sistema y la diferencia. Se aceptan por compatibilidad y se ignoran.
    private BigDecimal montoFinalSistema;

    private BigDecimal diferenciaArqueo;

    // Obligatoria cuando el monto físico no coincide con el del sistema
    @Size(max = 255, message = "La justificación no puede superar 255 caracteres")
    private String justificacion;
}
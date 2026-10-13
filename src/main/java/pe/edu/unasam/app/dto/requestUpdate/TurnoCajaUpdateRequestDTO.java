package pe.edu.unasam.app.dto.requestUpdate;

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
    private BigDecimal montoFinal;

    @NotNull(message = "El monto final del sistema es obligatorio")
    private BigDecimal montoFinalSistema;

    @NotNull(message = "La diferencia de arqueo es obligatoria")
    private BigDecimal diferenciaArqueo;
}
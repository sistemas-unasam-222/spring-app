package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCajaResponseDTO {
    private Long idMovimientoCaja;
    private BigDecimal monto;
    private OffsetDateTime fecha;
    private String motivo;
    private Long idTurnoCaja;
}
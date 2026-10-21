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
public class TurnoCajaResponseDTO {
    private Long idTurnoCaja;
    private OffsetDateTime apertura;
    private OffsetDateTime cierre;
    private BigDecimal montoInicial;
    private BigDecimal montoFinal;
    private BigDecimal montoFinalSistema;
    private BigDecimal diferenciaArqueo;
    private String justificacion;
    private Long idColaborador;
    private String idCaja;
    private String nombreCaja;
}
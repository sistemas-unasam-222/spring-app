package pe.edu.unasam.app.dto.response;

import lombok.*;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesResponseDTO {
    private Integer idSerie;
    private String serie;
    private Integer idTipoComprobante;
    private String tipoComprobante;
}
package pe.edu.unasam.app.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class EstadoContratoResponseDTO {

    private Integer idEstadoContrato;

    private String estadoContrato;
}

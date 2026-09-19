package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ClientesUpdateRequestDTO {

    @PositiveOrZero
    private Integer historial;

}



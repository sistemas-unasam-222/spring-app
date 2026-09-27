package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CargosUpdateRequestDTO {

    @Size(max = 45)
    private String cargo;
}

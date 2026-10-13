package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCajaUpdateRequestDTO {

    @NotBlank(message = "El motivo es obligatorio")
    private String motivo;
}
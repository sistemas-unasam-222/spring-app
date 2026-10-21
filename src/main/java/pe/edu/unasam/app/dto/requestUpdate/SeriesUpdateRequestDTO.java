package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeriesUpdateRequestDTO {

    @NotBlank(message = "La serie es obligatoria (ej. B001)")
    @Size(min = 4, max = 4, message = "La serie debe tener exactamente 4 caracteres")
    private String serie;

    @NotNull(message = "El ID del tipo de comprobante es obligatorio")
    private Integer idTipoComprobante;
}
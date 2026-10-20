package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoComprobanteUpdateRequestDTO {

    @NotBlank(message = "El tipo de comprobante no puede estar vacío")
    @Size(max = 45, message = "El tipo de comprobante no puede superar los 45 caracteres")
    private String tipoComprobante;
}
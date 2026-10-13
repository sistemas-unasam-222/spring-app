package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class TipoComprobanteUpdateRequestDTO {

    @NotBlank(message = "El tipo de comprobante no puede estar vacío")
    @Size(max = 45, message = "El tipo de comprobante no puede superar los 45 caracteres")
    private String tipoComprobante;
}
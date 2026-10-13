package pe.edu.unasam.app.dto.request;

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
public class MetodoPagoRequestDTO {

    @NotBlank(message = "El método de pago no puede estar vacío")
    @Size(max = 45, message = "El método de pago no puede superar los 45 caracteres")
    private String metodoPago;
}
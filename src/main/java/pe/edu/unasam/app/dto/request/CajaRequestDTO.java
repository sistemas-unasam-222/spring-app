package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CajaRequestDTO {

    @NotBlank(message = "El ID de la caja es obligatorio")
    @Size(max = 6, message = "El ID de la caja no puede superar los 6 caracteres")
    private String idCaja;

    @NotBlank(message = "El nombre de la caja es obligatorio")
    @Size(max = 45, message = "El nombre no puede superar los 45 caracteres")
    private String nombreCaja;

    @NotNull(message = "El número de la caja es obligatorio")
    @Min(value = 1, message = "El número debe ser mayor a 0")
    private Integer numero;

    @NotNull(message = "El ID del estado de caja es obligatorio")
    private Long idEstadoCaja;
}
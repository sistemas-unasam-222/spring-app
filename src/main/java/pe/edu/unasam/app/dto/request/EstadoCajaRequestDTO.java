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
public class EstadoCajaRequestDTO {

    @NotBlank(message = "El estado de caja no puede estar vacío")
    @Size(max = 45, message = "El estado de caja no puede superar los 45 caracteres")
    private String estadoCaja;
}
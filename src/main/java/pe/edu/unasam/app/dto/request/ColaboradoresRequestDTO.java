package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColaboradoresRequestDTO {

    @NotNull(message = "El ID del tercero es obligatorio")
    @Positive(message = "El ID del tercero debe ser positivo")
    private Long idtercero;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @PastOrPresent(message = "La fecha de ingreso no puede ser futura")
    private LocalDate fechaIngreso;
}


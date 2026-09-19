package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientesRequestDTO {

    @NotNull(message = "El ID del tercero es obligatorio")
    @Positive
    private Long idtercero;

    @PositiveOrZero(message = "El historial no puede ser negativo")
    @Builder.Default
    private Integer historial = 0;
}


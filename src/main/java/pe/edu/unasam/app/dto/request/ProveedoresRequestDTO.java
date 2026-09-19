package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProveedoresRequestDTO {

    @NotNull(message = "El ID del tercero es obligatorio")
    @Positive
    private Long idtercero;

    @NotBlank(message = "La página web es obligatoria")
    @Size(max = 80)
    @Pattern(
            regexp = "^(https?://)?([\\w-]+\\.)+[\\w-]+(/.*)?$",
            message = "La URL no tiene un formato válido"
    )
    private String paginaWeb;

}


package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CargosRequestDTO {
    @NotBlank(message = "El nombre del cargo es obligatorio")
    @Size(max = 45)
    private String cargo;
}

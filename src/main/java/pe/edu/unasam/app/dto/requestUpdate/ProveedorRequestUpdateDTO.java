package pe.edu.unasam.app.dto.requestUpdate;


import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProveedorRequestUpdateDTO {
    @Size(max = 80)
    @Pattern(regexp = "^(https?://)?([\\w-]+\\.)+[\\w-]+(/.*)?$")
    private String paginaWeb;
}

package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class PersonasUpdateRequestDTO {
    @Email
    @Size(max = 120)
    private String correo;

    @Pattern(regexp = "\\d{9}")
    private String celular;

    @Size(max = 200)
    private String direccion;

    @Size(max = 45)
    private String apellidoPa;

    @Size(max = 45)
    private String apellidoMa;

    @Size(max = 45)
    private String nombres;

}

package pe.edu.unasam.app.dto.requestUpdate;


import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder


public class UsuarioRequestUpdateDTO {

    @Size(min = 6, max = 100)
    private String passwd;   // cambiar contraseña

    @Positive
    private Integer idrol;   // cambiar rol
}

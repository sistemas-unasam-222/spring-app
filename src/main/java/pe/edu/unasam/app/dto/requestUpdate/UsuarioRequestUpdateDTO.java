package pe.edu.unasam.app.dto.requestUpdate;


import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder


public class UsuarioRequestUpdateDTO {

    // "      " pasaría @Size pero luego no se podría iniciar sesión (el login exige texto)
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    @Pattern(regexp = ".*\\S.*", message = "La contraseña no puede ser solo espacios")
    private String passwd;   // cambiar contraseña

    @Positive
    private Integer idrol;   // cambiar rol
}

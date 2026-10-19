package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonasRequestDTO {

    // Opcional: puede venir vacío o null (se guarda como null)
    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 120, message = "El correo no puede superar 120 caracteres")
    private String correo;

    @NotBlank(message = "El celular es obligatorio")
    @Pattern(regexp = "\\d{9}", message = "El celular debe tener 9 dígitos")
    private String celular;

    // Opcional: puede venir vacío o null (se guarda como null)
    @Size(max = 200, message = "La dirección no puede superar 200 caracteres")
    private String direccion;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos")
    private String dni;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(max = 45)
    private String apellidoPa;

    @NotBlank(message = "El apellido materno es obligatorio")
    @Size(max = 45)
    private String apellidoMa;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 45)
    private String nombres;
}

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
public class EmpresasRequestDTO {

    // Opcional: puede venir vacío o null (se guarda como null)
    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 120)
    private String correo;

    // Opcional: vacío o null se guarda como null
    @Pattern(regexp = "^$|\\d{9}", message = "El celular debe tener 9 dígitos")
    private String celular;

    // Opcional: puede venir vacío o null (se guarda como null)
    @Size(max = 200)
    private String direccion;

    @NotBlank(message = "El RUC es obligatorio")
    @Pattern(regexp = "\\d{11}", message = "El RUC debe tener 11 dígitos")
    private String ruc;

    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 85)
    private String razonSocial;

}


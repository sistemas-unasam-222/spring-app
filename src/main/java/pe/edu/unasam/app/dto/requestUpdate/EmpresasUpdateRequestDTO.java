package pe.edu.unasam.app.dto.requestUpdate;



import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder


public class EmpresasUpdateRequestDTO {
    @Email
    @Size(max = 120)
    private String correo;

    @Pattern(regexp = "\\d{9}")
    private String celular;

    @Size(max = 200)
    private String direccion;

    @Size(max = 85)
    private String razonSocial;

}



package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Registro de un cliente en un solo paso (desde Ventas o Clientes): crea la
 * persona (DNI de 8 dígitos) o empresa (RUC de 11) si todavía no existe y la
 * registra como cliente. Para una persona se usan nombres y apellidos; para
 * una empresa, "nombres" es la razón social.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteRapidoRequestDTO {

    @NotBlank(message = "El documento es obligatorio")
    @Pattern(regexp = "\\d{8}|\\d{11}", message = "Ingresa un DNI de 8 dígitos o un RUC de 11 dígitos")
    private String documento;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Size(max = 85)
    private String nombres;

    @Size(max = 45)
    private String apellidoPa;

    @Size(max = 45)
    private String apellidoMa;

    // Opcional: vacío o null se guarda como null
    @Pattern(regexp = "^$|\\d{9}", message = "El celular debe tener 9 dígitos")
    private String celular;

    // Opcionales: vacíos se guardan como null
    @Email(message = "El correo debe tener un formato válido")
    @Size(max = 120)
    private String correo;

    @Size(max = 200)
    private String direccion;
}

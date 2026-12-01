package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class UsuariosRequestDTO {

    @NotNull(message = "El ID del tercero es obligatorio")
    @Positive
    private Long idtercero;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 120)
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Solo letras, números, punto, guion y guion bajo")
    private String usuario;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 100, message = "La contraseña debe tener entre 6 y 100 caracteres")
    private String passwd;

    // Ya no se usa: el rol sale del cargo del contrato del colaborador
    @Positive
    private Integer idrol;

}




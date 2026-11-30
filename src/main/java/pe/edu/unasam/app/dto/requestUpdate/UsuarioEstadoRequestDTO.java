package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.NotNull;
import lombok.*;

// Habilitar (true) o deshabilitar (false) un usuario
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioEstadoRequestDTO {

    @NotNull
    private Boolean activo;
}

package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.time.Instant;

/**
 * Respuesta del login y de /api/auth/me. "rol" es el nombre tal como está en
 * la tabla roles (ej: "Dueño") y "codigoRol" su versión normalizada (DUENO,
 * CAJERO, VENDEDOR), que es la que se usa para los permisos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    private String token;      // solo en el login
    private Instant expiraEn;
    private Long idtercero;
    private String usuario;
    private String nombreCompleto;
    private String rol;
    private String codigoRol;
}

package pe.edu.unasam.app.dto.response;

import lombok.*;

// Datos de una persona según RENIEC (vía Decolecta).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultaDniResponseDTO {
    private String dni;
    private String nombres;
    private String apellidoPa;
    private String apellidoMa;
    private String nombreCompleto;
}

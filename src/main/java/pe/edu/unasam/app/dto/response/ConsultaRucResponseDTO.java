package pe.edu.unasam.app.dto.response;

import lombok.*;

// Datos de una empresa según SUNAT (vía Decolecta).
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultaRucResponseDTO {
    private String ruc;
    private String razonSocial;
    private String direccion;
    private String estado;      // ACTIVO, BAJA DE OFICIO, ...
    private String condicion;   // HABIDO, NO HABIDO, ...
}

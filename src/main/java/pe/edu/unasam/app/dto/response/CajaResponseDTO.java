package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CajaResponseDTO {
    private String idCaja;
    private String nombreCaja;
    private Integer numero;
    private Long idEstadoCaja;
    private String estadoCaja; // Aplanamos el nombre del estado para facilitar el frontend
}
package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetodoPagoResponseDTO {
    private Integer idMetodoPago;
    private String metodoPago;
}
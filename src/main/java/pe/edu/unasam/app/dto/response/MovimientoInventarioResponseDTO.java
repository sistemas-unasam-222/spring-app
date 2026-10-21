package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoInventarioResponseDTO {
    private Long idMovimiento;
    private OffsetDateTime fecha;
    private String idProducto;
    private String nombreProducto;
    private String tipo;
    private Integer cantidad;        // + entrada / - salida
    private Integer stockResultante; // null en el historial previo
    private String referencia;
    private String motivo;
    private String usuario;          // nombre de usuario que lo registró
}

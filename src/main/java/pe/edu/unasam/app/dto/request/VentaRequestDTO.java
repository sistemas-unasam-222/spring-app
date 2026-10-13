package pe.edu.unasam.app.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class VentaRequestDTO {
    @NotNull(message = "El ID del turno de caja es obligatorio")
    private Long idTurnoCaja;

    @NotNull(message = "El ID del cliente es obligatorio")
    private Long idCliente;

    @NotNull(message = "El ID del tipo de comprobante es obligatorio")
    private Long idTipoComprobante;

    @NotNull(message = "El ID del método de pago es obligatorio")
    private Long idMetodoPago;

    @NotNull(message = "El monto recibido es obligatorio")
    @DecimalMin(value = "0.00", message = "El monto recibido no puede ser negativo")
    private BigDecimal montoRecibido;

    @NotEmpty(message = "La venta debe tener al menos un producto")
    @Valid // Valida la lista interna
    private List<DetalleVentaRequestDTO> detalles;
}
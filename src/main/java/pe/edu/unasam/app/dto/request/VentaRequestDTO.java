package pe.edu.unasam.app.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaRequestDTO {

    @NotNull(message = "El ID de la serie es obligatorio")
    private Integer idSerie;

    // Opcional: Si no se envía o va vacío, el backend calcula el siguiente correlativo de 8 dígitos
    // Solo dígitos: un número con letras (ej. "A0000001") rompería el correlativo de la serie
    @Size(max = 8, message = "El número de comprobante no puede superar los 8 caracteres")
    @Pattern(regexp = "^\\s*\\d*\\s*$", message = "El número de comprobante solo puede tener dígitos")
    private String numero;

    @NotNull(message = "El ID del turno de caja es obligatorio")
    private Long idTurnoCaja;

    @NotNull(message = "El ID del cliente es obligatorio")
    private Long idCliente;

    @NotNull(message = "El ID del método de pago es obligatorio")
    private Integer idMetodoPago;

    @NotNull(message = "El monto recibido es obligatorio")
    @DecimalMin(value = "0.00", message = "El monto recibido no puede ser negativo")
    private BigDecimal montoRecibido;

    // @NotNull en cada elemento: un detalle vacío ([null]) da 400, no un error 500
    @NotEmpty(message = "La venta debe incluir al menos un producto")
    private List<@NotNull(message = "Hay un producto vacío en la venta") @Valid DetalleVentaRequestDTO> detalles;
}
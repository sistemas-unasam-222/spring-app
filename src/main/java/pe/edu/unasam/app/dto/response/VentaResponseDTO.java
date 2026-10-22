package pe.edu.unasam.app.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({
        "idVenta",
        "fecha",
        "idTurnoCaja",
        "estado",
        "comprobante",
        "cliente",
        "resumenPago",
        "detalles",
        "anulacion"
})
public class VentaResponseDTO {

    private Long idVenta;
    private OffsetDateTime fecha;
    private Long idTurnoCaja;
    private ComprobanteDTO comprobante;
    private ClienteDTO cliente;
    private ResumenPagoDTO resumenPago;
    private List<DetalleResponse> detalles;
    private String estado;           // EMITIDA o ANULADA
    private Long idUsuario;          // usuario que registró la venta
    private String vendedor;         // su nombre (para el ticket)
    private AnulacionDTO anulacion;  // solo si está anulada

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnulacionDTO {
        private OffsetDateTime fecha;
        private String motivo;
        private String usuario;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonPropertyOrder({"idTipoComprobante", "tipoComprobante", "idSerie", "serie", "numero", "comprobanteFormateado"})
    public static class ComprobanteDTO {
        private Integer idTipoComprobante;
        private String tipoComprobante;
        private Integer idSerie;
        private String serie;
        private String numero; // VARCHAR(8) -> Ej: "00000001"
        private String comprobanteFormateado; // Ej: "B001-00000001"
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonPropertyOrder({"idCliente", "nombreCompleto"})
    public static class ClienteDTO {
        private Long idCliente;
        private String nombreCompleto;
        private String numeroDocumento; // DNI o RUC (para el ticket)
        private String direccion;       // necesaria en factura
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonPropertyOrder({"idMetodoPago", "metodoPago", "subTotal", "igv", "total", "montoRecibido", "vuelto"})
    public static class ResumenPagoDTO {
        private Integer idMetodoPago;
        private String metodoPago;
        private BigDecimal subTotal;
        private BigDecimal igv;
        private BigDecimal total;
        private BigDecimal montoRecibido;
        private BigDecimal vuelto;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonPropertyOrder({"idDetalleVenta", "idProducto", "nombreProducto", "cantidad", "precioUnitario", "total", "stockActualDespues"})
    public static class DetalleResponse {
        private Long idDetalleVenta;
        private String idProducto;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal total;
        private Integer stockActualDespues;
    }
}
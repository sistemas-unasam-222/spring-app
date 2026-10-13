package pe.edu.unasam.app.dto.response;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Builder
public class VentaResponseDTO {
    private Long idVenta;
    private OffsetDateTime fecha;
    private BigDecimal subTotal;
    private BigDecimal igv;
    private BigDecimal total;
    private BigDecimal montoRecibido;
    private BigDecimal vuelto;

    // Datos aplanados
    private String cliente;
    private String comprobante;
    private String metodoPago;

    private List<DetalleResponse> detalles;

    @Getter
    @Builder
    public static class DetalleResponse {
        private String idproducto;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal total;
    }
}
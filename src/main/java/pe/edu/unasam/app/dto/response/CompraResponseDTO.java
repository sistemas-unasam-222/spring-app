package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraResponseDTO {
    private Long idCompra;
    private LocalDate fecha;
    private String proveedorId; // Aplanado
    private BigDecimal subTotal;
    private BigDecimal igv;
    private BigDecimal total;
    private List<DetalleCompraResponseDTO> detalles;
}

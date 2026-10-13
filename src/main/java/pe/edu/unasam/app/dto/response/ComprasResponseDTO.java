package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class ComprasResponseDTO {

    private Long idcompra;
    private LocalDate fecha;
    private BigDecimal subTotal;
    private BigDecimal igv;
    private BigDecimal total;

    private Long idProveedor;
    private String razonSocialProveedor;

    private List<DetalleCompraResponseDTO> detalles;
}


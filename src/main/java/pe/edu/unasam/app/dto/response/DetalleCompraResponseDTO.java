package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DetalleCompraResponseDTO {

    private Long iddetalleCompra;
    private Long idProducto;
    private String nombreProducto;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal total;
    private Integer stockActualDespues;  // stock después de la compra
}


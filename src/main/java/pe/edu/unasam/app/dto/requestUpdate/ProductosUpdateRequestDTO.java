package pe.edu.unasam.app.dto.requestUpdate;


import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProductosUpdateRequestDTO {


    @Size(max = 100)
    private String nombreProducto;

    @PositiveOrZero
    private BigDecimal precioCompra;

    @Positive
    private BigDecimal precioVenta;

    @PositiveOrZero
    private Integer stockMinimo;

    @Positive
    private Integer idCategoriaProducto;

    @Positive
    private Integer idEstadoProducto;

    @Positive
    private Integer idCalidadProducto;
}


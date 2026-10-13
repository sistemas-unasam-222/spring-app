package pe.edu.unasam.app.dto.response;


import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductosResponseDTO {
    private Long idproducto;
    private String nombreProducto;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;

    private Integer stockMinimo;
    private Integer stockActual;

    private String categoriaProducto;
    private Integer idCategoriaProducto;

    private String estadoProducto;
    private Integer idEstadoProducto;

    private String calidadProducto;
    private Integer idCalidadProducto;

    // 🔔 campo calculado
    private Boolean necesitaReposicion;
    private String mensajeAlerta; // "Reponer", "OK"

}


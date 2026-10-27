package pe.edu.unasam.app.dto.response;


import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductosResponseDTO {
    // 🔑 CAMBIO: String
    private String idproducto;

    private String nombreProducto;
    private String imagen;              // enlace a la foto (null = sin foto)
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
    private Boolean necesitaReposicion;
    private String mensajeAlerta;

}


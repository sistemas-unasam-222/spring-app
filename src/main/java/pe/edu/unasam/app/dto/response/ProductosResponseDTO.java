package pe.edu.unasam.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder // Activa el patrón Builder para una construcción segura
@NoArgsConstructor
@AllArgsConstructor
public class ProductosResponseDTO {

    private String idProducto;
    private String nombreProducto;
    private BigDecimal precioCompra;
    private BigDecimal precioVenta;
    private Integer stockActual;
    private Integer stockMinimo;

    // Datos aplanados (En vez de mandar IDs, mandamos el texto listo para la UI de React)
    private String categoria;
    private String estado;
    private String calidad;
}
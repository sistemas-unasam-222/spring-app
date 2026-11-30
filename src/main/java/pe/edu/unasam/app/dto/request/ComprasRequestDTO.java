package pe.edu.unasam.app.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder

public class ComprasRequestDTO {

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull @Positive
    private Long idProveedor;

    // @NotNull en cada elemento: un detalle vacío ([null]) da 400, no un error 500
    @NotEmpty(message = "Debe incluir al menos un producto")
    private List<@NotNull(message = "Hay un producto vacío en la compra") @Valid DetalleCompraRequestDTO> detalles;
}
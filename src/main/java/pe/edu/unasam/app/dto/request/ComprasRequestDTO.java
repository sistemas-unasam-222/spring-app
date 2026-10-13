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

    @NotEmpty(message = "Debe incluir al menos un producto")
    @Valid
    private List<DetalleCompraRequestDTO> detalles;
}
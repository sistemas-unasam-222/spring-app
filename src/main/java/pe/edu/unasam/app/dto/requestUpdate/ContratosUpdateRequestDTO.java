package pe.edu.unasam.app.dto.requestUpdate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContratosUpdateRequestDTO {

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    @Positive
    private Integer idEstadoContrato;

    @Positive
    private Integer idCargo;

    @AssertTrue(message = "La fecha de fin debe ser mayor o igual a la fecha de inicio")
    public boolean isFechasValidas() {
        if (fechaInicio == null || fechaFin == null) return true;
        return !fechaFin.isBefore(fechaInicio);
    }
}

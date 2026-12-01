package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratosRequestDTO {

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate fechaInicio;

    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDate fechaFin;

    // Opcional: sin estado, el backend lo calcula por las fechas (Activo /
    // Finalizado). Solo se envía para Despedido o Renunciado.
    @Positive
    private Integer idEstadoContrato;

    @NotNull(message = "El cargo es obligatorio")
    @Positive
    private Integer idCargo;

    @NotNull(message = "El colaborador es obligatorio")
    @Positive
    private Long idColaborador;

    @AssertTrue(message = "La fecha de fin debe ser mayor o igual a la fecha de inicio")
    public boolean isFechasValidas() {
        if (fechaInicio == null || fechaFin == null) return true;
        return !fechaFin.isBefore(fechaInicio);
    }
}

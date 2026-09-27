package pe.edu.unasam.app.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class ContratosResponseDTO {

    private Long idcontrato;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estadoContrato;
    private Integer idEstadoContrato;
    private String cargo;
    private Integer idCargo;
    private Long idColaborador;
    private String nombreColaborador;
    private Integer duracionMeses;   // campo calculado
    private Boolean vigente;         // campo calculado
}

package pe.edu.unasam.app.dto.response;


import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ColaboradoresResponseDTO {

    private Long idtercero;
    private String nombreCompleto;
    private String correo;
    private String celular;
    private LocalDate fechaIngreso;
    private Integer aniosAntiguedad;
}



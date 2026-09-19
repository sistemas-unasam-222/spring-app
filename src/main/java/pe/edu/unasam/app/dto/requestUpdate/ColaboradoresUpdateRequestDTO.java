package pe.edu.unasam.app.dto.requestUpdate;


import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder


public class ColaboradoresUpdateRequestDTO {
    @PastOrPresent
    private LocalDate fechaIngreso;
}
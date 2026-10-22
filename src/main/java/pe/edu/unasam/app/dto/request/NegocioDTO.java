package pe.edu.unasam.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Datos del negocio (se usa para leer y para guardar). Encabezado y pie de
 * los tickets de venta.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NegocioDTO {
    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 100)
    private String razonSocial;

    @Size(max = 100)
    private String nombreComercial;

    // Opcional: vacío o un RUC de 11 dígitos
    @Pattern(regexp = "^$|\\d{11}", message = "El RUC debe tener 11 dígitos")
    private String ruc;

    @Size(max = 200)
    private String direccion;

    @Size(max = 20)
    private String telefono;

    @Size(max = 255)
    private String mensajeTicket;
}

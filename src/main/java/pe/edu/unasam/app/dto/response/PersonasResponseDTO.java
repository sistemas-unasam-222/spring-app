package pe.edu.unasam.app.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class PersonasResponseDTO {
    private Long idTercero;
    private String correo;
    private String celular;
    private String direccion;
    private String dni;
    private String apellidoPa;
    private String apellidoMa;
    private String nombres;
    private String nombreCompleto;
}



package pe.edu.unasam.app.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class EmpresasResponseDTO {
    private Long idtercero;
    private String correo;
    private String celular;
    private String direccion;
    private String ruc;
    private String razonSocial;
}

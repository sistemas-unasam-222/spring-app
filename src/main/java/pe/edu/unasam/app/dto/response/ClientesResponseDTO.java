package pe.edu.unasam.app.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ClientesResponseDTO {
    private Long idtercero;
    private String nombreCompleto;
    private String correo;
    private String celular;
    private Integer historial;
    private String categoriaCliente;
}

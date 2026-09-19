package pe.edu.unasam.app.dto.response;



import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class ProveedoresResponseDTO {
    private Long idtercero;
    private String razonSocial;
    private String ruc;
    private String correo;
    private String celular;
    private String paginaWeb;
    private Integer cantidadCompras;
}

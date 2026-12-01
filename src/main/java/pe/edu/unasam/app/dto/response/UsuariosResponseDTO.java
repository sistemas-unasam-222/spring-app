package pe.edu.unasam.app.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class UsuariosResponseDTO {

    private Long idtercero;
    private String usuario;
    private String correo;
    private String nombreCompleto;
    private String rol;
    private Boolean activo;
    // Habilitado, Deshabilitado, Finalizado, Despedido, Renunciado o Sin contrato
    private String estadoAcceso;

}


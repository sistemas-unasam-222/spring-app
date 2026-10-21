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

    // Datos del tercero, para no tener que consultar /api/terceros aparte
    private String numeroDocumento; // DNI (persona) o RUC (empresa)
    private String nombres;         // persona: nombres / empresa: razón social
    private String apellidoPa;
    private String apellidoMa;
    private String direccion;
}

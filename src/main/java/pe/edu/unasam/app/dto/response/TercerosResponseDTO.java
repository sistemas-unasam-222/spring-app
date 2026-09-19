package pe.edu.unasam.app.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // oculta campos null en JSON
public class TercerosResponseDTO {

    // Comunes
    private Long idTercero;
    private String correo;
    private String celular;
    private String direccion;
    private String tipoEntidad;

    // Persona (solo si es Persona)
    private String dni;
    private String apellidoPa;
    private String apellidoMa;
    private String nombres;

    // Empresa (solo si es Empresa)
    private String ruc;
    private String razonSocial;

    // Flags de roles
    private Boolean esCliente;
    private Boolean esColaborador;
    private Boolean esProveedor;
    private Boolean esUsuario;

    // Detalles de rol (solo si aplican)
    private LocalDate fechaIngreso;
    private Integer historial;
    private String paginaWeb;
    private String usuario;
    private String rol;

}


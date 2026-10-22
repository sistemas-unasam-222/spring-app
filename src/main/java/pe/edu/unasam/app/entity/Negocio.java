package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Datos del negocio para el encabezado de los tickets. Una sola fila
 * (idnegocio = 1) que edita el dueño.
 */
@Entity
@Table(name = "negocio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Negocio {

    public static final int ID_UNICO = 1;

    @Id
    @Column(name = "idnegocio")
    private Integer idNegocio;

    @Column(name = "razon_social", nullable = false, length = 100)
    private String razonSocial;

    @Column(name = "nombre_comercial", length = 100)
    private String nombreComercial;

    @Column(name = "ruc", length = 11)
    private String ruc;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "telefono", length = 20)
    private String telefono;

    // Mensaje al pie del ticket (ej: "¡Gracias por su compra!")
    @Column(name = "mensaje_ticket", length = 255)
    private String mensajeTicket;
}

package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "estado_contrato")
public class EstadoContrato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name = "idestado_contrato")
    private Integer idEstadoContrato;

    @Column(name = "estado_contrato", nullable = false)
    private String estadoContrato;
}

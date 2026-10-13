package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estado_caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EstadoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idestado_caja")
    @EqualsAndHashCode.Include
    private Long idEstadoCaja; // Según tu SQL general, las PKS son BIGINT (Long)

    @Column(name = "estado_caja", nullable = false, unique = true, length = 45)
    private String estadoCaja;
}
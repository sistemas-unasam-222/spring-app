package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Cajas {

    @Id
    @Column(name = "idcaja", length = 6)
    @EqualsAndHashCode.Include
    private String id;

    @Column(name = "nombre_caja", nullable = false, length = 45)
    private String nombreCaja;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idestado_caja", nullable = false)
    private EstadoCaja estadoCaja;
}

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
public class Caja {

    // Nota: NO lleva @GeneratedValue porque es un VARCHAR manual
    @Id
    @Column(name = "idcaja", length = 6)
    @EqualsAndHashCode.Include
    private String idCaja;

    @Column(name = "nombre_caja", nullable = false, length = 45)
    private String nombreCaja;

    @Column(name = "numero", nullable = false)
    private Integer numero;

    // Relación de Muchos a Uno con estado_caja
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idestado_caja", nullable = false)
    private EstadoCaja estadoCaja;
}
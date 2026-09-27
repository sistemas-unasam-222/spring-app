package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cargos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cargos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcarog")
    @EqualsAndHashCode.Include
    private Integer idCargo;

    @Column(name = "cargo", nullable = false)
    private String cargo;

}

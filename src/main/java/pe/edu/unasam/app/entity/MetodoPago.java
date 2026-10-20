package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "metodo_pago")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MetodoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmetodo_pago")
    @EqualsAndHashCode.Include
    private Integer idMetodoPago;

    @Column(name = "metodo_pago", nullable = false, unique = true, length = 45)
    private String metodoPago;
}
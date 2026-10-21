package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipo_comprobante")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TipoComprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idtipo_comprobante")
    @EqualsAndHashCode.Include
    private Integer idTipoComprobante;

    @Column(name = "tipo_comprobante", nullable = false, unique = true, length = 45)
    private String tipoComprobante;
}
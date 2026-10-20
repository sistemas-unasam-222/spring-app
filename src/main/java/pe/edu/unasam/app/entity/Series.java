package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "series")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Series {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idserie")
    @EqualsAndHashCode.Include
    private Integer idSerie;

    @Column(name = "serie", nullable = false, unique = true, length = 4)
    private String serie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtipo_comprobante", nullable = false)
    private TipoComprobante tipoComprobante;
}
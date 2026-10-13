package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "movimiento_caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovimientoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmovimiento_caja")
    @EqualsAndHashCode.Include
    private Long idMovimientoCaja;

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha", nullable = false)
    private OffsetDateTime fecha;

    @Column(name = "motivo", nullable = false, columnDefinition = "TEXT")
    private String motivo;

    // Relación con TurnoCaja
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idturno_caja", nullable = false)
    private TurnoCaja turnoCaja;

    @PrePersist
    protected void onCreate() {
        if (fecha == null) {
            fecha = OffsetDateTime.now();
        }
    }
}
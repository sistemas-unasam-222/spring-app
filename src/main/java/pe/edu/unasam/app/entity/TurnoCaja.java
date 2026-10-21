package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "turno_caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TurnoCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idturno_caja")
    @EqualsAndHashCode.Include
    private Long idTurnoCaja;

    @Column(name = "apertura", nullable = false)
    private OffsetDateTime apertura;

    @Column(name = "cierre")
    private OffsetDateTime cierre;

    @Column(name = "monto_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoInicial;

    @Column(name = "monto_final", precision = 10, scale = 2)
    private BigDecimal montoFinal;

    @Column(name = "monto_final_sistema", precision = 10, scale = 2)
    private BigDecimal montoFinalSistema;

    @Column(name = "diferencia_arqueo", precision = 10, scale = 2)
    private BigDecimal diferenciaArqueo;

    // Motivo de la diferencia de arqueo (obligatorio si la diferencia no es 0)
    @Column(name = "justificacion", length = 255)
    private String justificacion;

    // Relación con Colaboradores
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcolaborador", nullable = false)
    private Colaboradores colaborador;

    // Relación con Caja
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcaja", nullable = false)
    private Caja caja;

    @PrePersist
    protected void onCreate() {
        if (apertura == null) {
            apertura = OffsetDateTime.now();
        }
        if (montoInicial == null) {
            montoInicial = BigDecimal.ZERO;
        }
    }
}
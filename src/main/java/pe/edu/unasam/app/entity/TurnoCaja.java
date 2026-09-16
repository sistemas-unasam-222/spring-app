package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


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
    private Long id;

    @Column(name = "apertura", nullable = false)
    private LocalDateTime apertura;

    @Column(name = "cierre")
    private LocalDateTime cierre;

    @Column(name = "monto_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoInicial;

    @Column(name = "monto_final", precision = 10, scale = 2)
    private BigDecimal montoFinal;

    @Column(name = "monto_final_sistema", precision = 10, scale = 2)
    private BigDecimal montoFinalSistema;

    @Column(name = "diferencia_arqueo", precision = 10, scale = 2)
    private BigDecimal diferenciaArqueo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcolaborador", nullable = false)
    private Colaboradores colaborador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcaja", nullable = false)
    private Cajas caja;
}

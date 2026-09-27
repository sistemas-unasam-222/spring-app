package pe.edu.unasam.app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Table(name = "contratos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Contratos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcontrato")
    @EqualsAndHashCode.Include
    private Long idContrato;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idestado_contrato", nullable = false)
    private EstadoContrato estadoContrato;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcargo", nullable = false)
    private Cargos cargo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcolaborador", nullable = false)
    private Colaboradores colaborador;

}

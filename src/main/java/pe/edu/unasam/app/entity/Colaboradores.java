package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Table(name = "colaboradores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Colaboradores {
    @Id
    @Column(name = "idtercero")
    @EqualsAndHashCode.Include
    private Long idtercero;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "idtercero")
    private Terceros tercero;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;
}

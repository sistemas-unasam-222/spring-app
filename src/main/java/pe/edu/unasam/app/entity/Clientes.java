package pe.edu.unasam.app.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clientes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Clientes {
    @Id
    @Column(name = "idtercero")
    @EqualsAndHashCode.Include
    private Long idtercero;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "idtercero")
    private Terceros tercero;

    @Column(name = "historial", nullable = false)
    private Integer historial;
}





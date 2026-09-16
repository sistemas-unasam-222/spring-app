package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;



@Entity
@Table(name = "proveedores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)


public class Proveedores {

    @Id
    @Column(name = "idtercero")
    @EqualsAndHashCode.Include
    private Long idtercero;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "idtercero")
    private Terceros tercero;

    @Column(name = "pagina_web", nullable = false, length = 80)
    private String paginaWeb;
}

package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)



public class Usuarios {
    @Id
    @Column(name = "idtercero")
    @EqualsAndHashCode.Include
    private Long idtercero;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "idtercero")
    private Terceros tercero;

    @Column(name = "usuario", nullable = false, unique = true, length = 120)
    private String usuario;

    @Column(name = "passwd", nullable = false, length = 255)
    private String passwd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idrol", nullable = false)
    private Roles rol;

    // false = deshabilitado (ya no trabaja aquí): no puede iniciar sesión.
    // No se borra para conservar su historial.
    @Builder.Default
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;
}

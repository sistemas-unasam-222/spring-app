package pe.edu.unasam.app.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


@Entity
@Table(name = "terceros")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Terceros {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idtercero")
    @EqualsAndHashCode.Include
    private Long idtercero;

    @Column(name = "correo", length = 120)          // opcional (null si el cliente no lo da)
    private String correo;

    @Column(name = "celular", nullable = false, length = 9)
    private String celular;

    @Column(name = "direccion", length = 200)       // opcional
    private String direccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtipo_entidad", nullable = false)
    private TipoEntidad tipoEntidad;

}

package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "personas")
@PrimaryKeyJoinColumn(name = "idtercero")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Personas extends Terceros{
    @Column(name = "dni", nullable = false, unique = true, length = 8)
    @EqualsAndHashCode.Include
    private String dni;

    @Column(name = "apellido_pa", nullable = false, length = 45)
    private String apellidoPa;

    @Column(name = "apellido_ma", nullable = false, length = 45)
    private String apellidoMa;

    @Column(name = "nombres", nullable = false, length = 45)
    private String nombres;

}


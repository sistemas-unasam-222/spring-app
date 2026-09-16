package pe.edu.unasam.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "empresas")
@PrimaryKeyJoinColumn(name = "idtercero")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, onlyExplicitlyIncluded = true)

public class Empresas extends Terceros{

    @Column(name = "ruc", nullable = false, unique = true, length = 11)
    @EqualsAndHashCode.Include
    private String ruc;

    @Column(name = "razon_social", nullable = false, length = 85)
    private String razonSocial;
}

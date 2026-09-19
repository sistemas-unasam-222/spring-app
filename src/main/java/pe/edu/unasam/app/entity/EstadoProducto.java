package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "estado_producto")
public class EstadoProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idestado_producto", nullable = false)
    private Integer idEstadoProducto;

    @Column(name = "estado_producto", nullable = false)
    private String estadoProducto;
}

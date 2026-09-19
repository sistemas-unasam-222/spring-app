package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "calidad_producto")
public class CalidadProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcalidad_producto", nullable = false)
    private Integer idCalidadProducto;

    @Column(name = "calidad_producto", nullable = false)
    private String CalidadProducto;
}

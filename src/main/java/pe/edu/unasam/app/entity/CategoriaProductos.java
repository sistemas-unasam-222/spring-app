package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "categoria_productos")
public class CategoriaProductos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcategoria_producto", nullable = false)
    private Integer idCategoriaProducto;

    @Column(name = "categoria_producto", nullable = false)
    private String categoriaProducto;


}

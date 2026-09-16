package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "personas")
public class CalidadProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCalidadProducto;
    private String CalidadProducto;
}

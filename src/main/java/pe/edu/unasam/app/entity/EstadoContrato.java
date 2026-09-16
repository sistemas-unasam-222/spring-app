package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "estado_contrato")
public class EstadoContrato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEstadoContrato;
    private String estadoContrato;
}

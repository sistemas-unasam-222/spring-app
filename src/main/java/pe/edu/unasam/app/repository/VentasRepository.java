package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Ventas;

public interface VentasRepository extends JpaRepository<Ventas,Long> {
}

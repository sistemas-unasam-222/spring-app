package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.DetalleCompras;

public interface DetalleCompraRepository extends JpaRepository<DetalleCompras, Long> {

}

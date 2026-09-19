package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.CalidadProducto;

import java.util.Optional;

public interface CalidadProductoRepository extends JpaRepository<CalidadProducto, Integer> {

    Optional<CalidadProducto> findByCalidadProducto(String calidadProducto);
}

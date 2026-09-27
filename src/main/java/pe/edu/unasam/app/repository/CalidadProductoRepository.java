package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.CalidadProducto;

import java.util.Optional;

@Repository
public interface CalidadProductoRepository extends JpaRepository<CalidadProducto, Integer> {

    Optional<CalidadProducto> findByCalidadProducto(String calidadProducto);
}

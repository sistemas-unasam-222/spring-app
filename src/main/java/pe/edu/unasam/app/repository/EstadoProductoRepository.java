package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.EstadoProducto;

import java.util.Optional;


@Repository
public interface EstadoProductoRepository extends JpaRepository<EstadoProducto, Integer> {

    Optional<EstadoProducto> findByEstadoProductoIgnoreCase(String estadoProducto);
}

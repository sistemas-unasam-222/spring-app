package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Productos;

import java.util.Optional;

@Repository
public interface ProductosRepository extends JpaRepository<Productos, String> {

    Optional<Productos> findByNombreProducto(String nombreProducto);
}

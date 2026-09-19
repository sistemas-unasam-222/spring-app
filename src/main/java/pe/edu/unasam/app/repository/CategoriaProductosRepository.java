package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.CategoriaProductos;

import java.util.Optional;

public interface CategoriaProductosRepository  extends JpaRepository<CategoriaProductos, Integer> {

    Optional<CategoriaProductos> findByCategoriaProducto(String categoriaProducto);

}

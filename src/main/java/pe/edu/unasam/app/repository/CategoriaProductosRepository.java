package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.CategoriaProductos;

import java.util.Optional;

@Repository
public interface CategoriaProductosRepository  extends JpaRepository<CategoriaProductos, Integer> {

    Optional<CategoriaProductos> findByCategoriaProducto(String categoriaProducto);

}

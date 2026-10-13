package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Productos;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductosRepository extends JpaRepository<Productos, String> {


    Optional<Productos> findByNombreProducto(String nombreProducto);

    boolean existsByNombreProducto(String nombreProducto);

    boolean existsByIdproducto(String idproducto);

    @Query("SELECT p FROM Productos p WHERE p.stockActual <= p.stockMinimo")
    List<Productos> findProductosConStockBajo();

}



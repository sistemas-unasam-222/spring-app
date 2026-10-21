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

    // Productos con su categoría, estado y calidad en una sola consulta
    @Query("SELECT p FROM Productos p LEFT JOIN FETCH p.categoriaProducto "
            + "LEFT JOIN FETCH p.estadoProducto LEFT JOIN FETCH p.calidadProducto ORDER BY p.idproducto")
    List<Productos> listarConDetalle();

    @Query("SELECT p FROM Productos p WHERE p.stockActual <= p.stockMinimo")
    List<Productos> findProductosConStockBajo();

}



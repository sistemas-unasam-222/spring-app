package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unasam.app.entity.MovimientoInventario;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    // Kardex de un producto, del más reciente al más antiguo (con el producto en la misma consulta)
    @Query("SELECT m FROM MovimientoInventario m JOIN FETCH m.producto p LEFT JOIN FETCH p.categoriaProducto LEFT JOIN FETCH p.estadoProducto LEFT JOIN FETCH p.calidadProducto "
            + "WHERE m.producto.idproducto = :idProducto ORDER BY m.fecha DESC, m.idMovimientoInventario DESC")
    List<MovimientoInventario> kardexDeProducto(@Param("idProducto") String idProducto);
}

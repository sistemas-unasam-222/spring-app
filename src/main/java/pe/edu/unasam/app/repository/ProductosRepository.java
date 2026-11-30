package pe.edu.unasam.app.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Productos;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProductosRepository extends JpaRepository<Productos, String> {


    boolean existsByNombreProducto(String nombreProducto);

    boolean existsByIdproducto(String idproducto);

    // Productos con su categoría, estado y calidad en una sola consulta
    @Query("SELECT p FROM Productos p LEFT JOIN FETCH p.categoriaProducto "
            + "LEFT JOIN FETCH p.estadoProducto LEFT JOIN FETCH p.calidadProducto ORDER BY p.idproducto")
    List<Productos> listarConDetalle();

    // Bloquea los productos (SELECT ... FOR UPDATE) hasta que termine la
    // transacción: dos ventas/compras/ajustes a la vez sobre el mismo producto
    // esperan su turno y ninguna pisa el stock de la otra. Se bloquean siempre
    // en el mismo orden (por código) para que dos operaciones no se traben.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Productos p WHERE p.idproducto IN :ids ORDER BY p.idproducto")
    List<Productos> bloquearParaActualizar(@Param("ids") Collection<String> ids);

    // Cambia solo la foto, sin tocar stock ni precios
    @Transactional
    @Modifying
    @Query("UPDATE Productos p SET p.imagenUrl = :url WHERE p.idproducto = :id")
    int actualizarImagen(@Param("id") String id, @Param("url") String url);

}



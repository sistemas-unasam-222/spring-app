package pe.edu.unasam.app.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Compras;

import java.time.LocalDate;
import java.util.List;

public interface ComprasRepository extends JpaRepository<Compras, Long>{

    // Compras con proveedor (y su tercero), detalles y productos en una consulta
    String CONSULTA_COMPRA = "SELECT DISTINCT c FROM Compras c JOIN FETCH c.proveedor pr JOIN FETCH pr.tercero "
            + "LEFT JOIN FETCH c.detalles d LEFT JOIN FETCH d.producto p "
            + "LEFT JOIN FETCH p.categoriaProducto LEFT JOIN FETCH p.estadoProducto LEFT JOIN FETCH p.calidadProducto ";

    @Query(CONSULTA_COMPRA + "ORDER BY c.idcompra, d.iddetalleCompra")
    List<Compras> listarConDetalle();

    @Query(CONSULTA_COMPRA + "WHERE pr.idtercero = :idProveedor ORDER BY c.idcompra, d.iddetalleCompra")
    List<Compras> listarDeProveedor(@Param("idProveedor") Long idProveedor);

    @Query(CONSULTA_COMPRA + "WHERE c.fecha BETWEEN :desde AND :hasta ORDER BY c.idcompra, d.iddetalleCompra")
    List<Compras> listarEntreFechas(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    // Cantidad de compras de cada proveedor: [idtercero, cantidad]
    @Query("SELECT c.proveedor.idtercero, COUNT(c) FROM Compras c GROUP BY c.proveedor.idtercero")
    List<Object[]> contarPorProveedor();

    long countByProveedor_Idtercero(Long idtercero);

}

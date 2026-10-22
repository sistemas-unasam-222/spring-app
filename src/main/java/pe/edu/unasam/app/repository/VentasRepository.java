package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.dto.response.TotalesVentasTurno;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unasam.app.entity.Ventas;

import java.util.List;
import java.util.Optional;

public interface VentasRepository extends JpaRepository<Ventas, Long> {

    // Obtiene el último número (como String de 8 dígitos) emitido para una serie específica
    @Query("SELECT MAX(v.numero) FROM Ventas v WHERE v.serie.idSerie = :idSerie")
    Optional<String> obtenerUltimoNumeroPorSerie(@Param("idSerie") Integer idSerie);

    // Verifica si ya existe la combinación de serie + número
    boolean existsBySerie_IdSerieAndNumero(Integer idSerie, String numero);

    // Total vendido en un turno: solo en efectivo (lo que entra al cajón)
    // o con los demás medios de pago (Yape, Plin, transferencia...)
    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Ventas v WHERE v.turnoCaja.idTurnoCaja = :idTurno "
            + "AND v.estado = 'EMITIDA' AND LOWER(v.metodoPago.metodoPago) LIKE '%efectivo%'")
    BigDecimal sumarEfectivoPorTurno(@Param("idTurno") Long idTurno);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Ventas v WHERE v.turnoCaja.idTurnoCaja = :idTurno "
            + "AND v.estado = 'EMITIDA' AND LOWER(v.metodoPago.metodoPago) NOT LIKE '%efectivo%'")
    BigDecimal sumarOtrosMediosPorTurno(@Param("idTurno") Long idTurno);

    // Efectivo y otros medios del turno en UNA consulta (ventas emitidas)
    @Query("SELECT new pe.edu.unasam.app.dto.response.TotalesVentasTurno("
            + "COALESCE(SUM(CASE WHEN LOWER(mp.metodoPago) LIKE '%efectivo%' THEN v.total ELSE 0 END), 0), "
            + "COALESCE(SUM(CASE WHEN LOWER(mp.metodoPago) NOT LIKE '%efectivo%' THEN v.total ELSE 0 END), 0)) "
            + "FROM Ventas v JOIN v.metodoPago mp WHERE v.turnoCaja.idTurnoCaja = :idTurno AND v.estado = 'EMITIDA'")
    TotalesVentasTurno totalesDelTurno(@Param("idTurno") Long idTurno);

    // Lista las ventas desde la más reciente hasta la más antigua
    List<Ventas> findAllByOrderByIdVentaDesc();

    // Trae cada venta con todo lo que necesita la respuesta (serie, tipo de
    // comprobante, método de pago, turno, cliente con su tercero, detalles y
    // productos) en UNA sola consulta, en lugar de varias consultas por venta.
    String CONSULTA_VENTA_COMPLETA = "SELECT DISTINCT v FROM Ventas v "
            + "JOIN FETCH v.serie s JOIN FETCH s.tipoComprobante "
            + "JOIN FETCH v.metodoPago JOIN FETCH v.turnoCaja "
            + "JOIN FETCH v.cliente c JOIN FETCH c.tercero "
            + "LEFT JOIN FETCH v.detalles d LEFT JOIN FETCH d.producto p "
            + "LEFT JOIN FETCH p.categoriaProducto LEFT JOIN FETCH p.estadoProducto LEFT JOIN FETCH p.calidadProducto ";

    @Query(CONSULTA_VENTA_COMPLETA + "ORDER BY v.idVenta DESC")
    List<Ventas> listarConDetalles();

    @Query(CONSULTA_VENTA_COMPLETA + "WHERE v.idVenta = :id")
    Optional<Ventas> buscarConDetalles(@Param("id") Long id);
}
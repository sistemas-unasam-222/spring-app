package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.dto.response.TotalesVentasTurno;
import pe.edu.unasam.app.dto.response.VentasPorMetodoPago;
import pe.edu.unasam.app.dto.response.VentasPorTurno;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unasam.app.entity.Ventas;

import java.util.List;
import java.util.Optional;

public interface VentasRepository extends JpaRepository<Ventas, Long> {

    // Último número emitido en una serie, como número (no como texto: así un
    // valor raro guardado a mano no rompe el correlativo)
    @Query("SELECT MAX(CAST(v.numero AS Long)) FROM Ventas v WHERE v.serie.idSerie = :idSerie")
    Optional<Long> obtenerUltimoNumeroPorSerie(@Param("idSerie") Integer idSerie);

    // Verifica si ya existe la combinación de serie + número
    boolean existsBySerie_IdSerieAndNumero(Integer idSerie, String numero);

    // ¿La serie ya tiene comprobantes emitidos?
    boolean existsBySerie_IdSerie(Integer idSerie);

    // Efectivo y otros medios del turno en UNA consulta (ventas emitidas)
    @Query("SELECT new pe.edu.unasam.app.dto.response.TotalesVentasTurno("
            + "COALESCE(SUM(CASE WHEN LOWER(mp.metodoPago) LIKE '%efectivo%' THEN v.total ELSE 0 END), 0), "
            + "COALESCE(SUM(CASE WHEN LOWER(mp.metodoPago) NOT LIKE '%efectivo%' THEN v.total ELSE 0 END), 0)) "
            + "FROM Ventas v JOIN v.metodoPago mp WHERE v.turnoCaja.idTurnoCaja = :idTurno AND v.estado = 'EMITIDA'")
    TotalesVentasTurno totalesDelTurno(@Param("idTurno") Long idTurno);

    // Ventas emitidas del turno por método de pago. Incluye los métodos sin
    // ventas (en cero) para que el cierre muestre siempre todos los medios.
    @Query("SELECT new pe.edu.unasam.app.dto.response.VentasPorMetodoPago("
            + "mp.metodoPago, COUNT(v), COALESCE(SUM(v.total), 0)) "
            + "FROM MetodoPago mp LEFT JOIN Ventas v ON v.metodoPago = mp "
            + "AND v.turnoCaja.idTurnoCaja = :idTurno AND v.estado = 'EMITIDA' "
            + "GROUP BY mp.idMetodoPago, mp.metodoPago ORDER BY mp.idMetodoPago")
    List<VentasPorMetodoPago> ventasPorMetodoDelTurno(@Param("idTurno") Long idTurno);

    long countByTurnoCaja_IdTurnoCajaAndEstado(Long idTurnoCaja, String estado);

    // Ventas emitidas de varios turnos a la vez (historial de caja)
    @Query("SELECT new pe.edu.unasam.app.dto.response.VentasPorTurno("
            + "v.turnoCaja.idTurnoCaja, COUNT(v), COALESCE(SUM(v.total), 0)) "
            + "FROM Ventas v WHERE v.turnoCaja.idTurnoCaja IN :ids AND v.estado = 'EMITIDA' "
            + "GROUP BY v.turnoCaja.idTurnoCaja")
    List<VentasPorTurno> ventasDeTurnos(@Param("ids") List<Long> ids);

    // Ventas anuladas DESPUÉS de cerrar su turno (solo puede hacerlo el dueño).
    // El cierre no se modifica: el historial muestra un aviso con estas ventas.
    @Query("SELECT new pe.edu.unasam.app.dto.response.VentasPorTurno("
            + "v.turnoCaja.idTurnoCaja, COUNT(v), COALESCE(SUM(v.total), 0)) "
            + "FROM Ventas v WHERE v.turnoCaja.idTurnoCaja IN :ids AND v.estado = 'ANULADA' "
            + "AND v.fechaAnulacion > v.turnoCaja.cierre GROUP BY v.turnoCaja.idTurnoCaja")
    List<VentasPorTurno> anuladasDespuesDelCierre(@Param("ids") List<Long> ids);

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

    // Bloquea la venta (SELECT ... FOR UPDATE) para anularla: si llegan dos
    // anulaciones a la vez (doble clic), la segunda espera y ya la ve ANULADA.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM Ventas v WHERE v.idVenta = :id")
    Optional<Ventas> bloquearParaAnular(@Param("id") Long id);
}
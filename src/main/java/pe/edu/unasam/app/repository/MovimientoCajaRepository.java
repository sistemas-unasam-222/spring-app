package pe.edu.unasam.app.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import pe.edu.unasam.app.dto.response.TotalesMovimientosTurno;
import pe.edu.unasam.app.entity.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    // Método para listar todos los movimientos de un turno específico (útil para el arqueo de caja)
    List<MovimientoCaja> findByTurnoCajaIdTurnoCaja(Long idTurnoCaja);

    // Ingresos y egresos del turno por separado (egresos en positivo)
    @Query("SELECT new pe.edu.unasam.app.dto.response.TotalesMovimientosTurno("
            + "COALESCE(SUM(CASE WHEN m.monto > 0 THEN m.monto ELSE 0 END), 0), "
            + "COALESCE(SUM(CASE WHEN m.monto < 0 THEN -m.monto ELSE 0 END), 0)) "
            + "FROM MovimientoCaja m WHERE m.turnoCaja.idTurnoCaja = :idTurno")
    TotalesMovimientosTurno totalesDelTurno(@Param("idTurno") Long idTurno);
}
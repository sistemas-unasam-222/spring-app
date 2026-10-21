package pe.edu.unasam.app.repository;

import java.math.BigDecimal;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import pe.edu.unasam.app.entity.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    // Método para listar todos los movimientos de un turno específico (útil para el arqueo de caja)
    List<MovimientoCaja> findByTurnoCajaIdTurnoCaja(Long idTurnoCaja);

    // Suma neta de los movimientos del turno (ingresos positivos, egresos negativos)
    @Query("SELECT COALESCE(SUM(m.monto), 0) FROM MovimientoCaja m WHERE m.turnoCaja.idTurnoCaja = :idTurno")
    BigDecimal sumarPorTurno(@Param("idTurno") Long idTurno);
}
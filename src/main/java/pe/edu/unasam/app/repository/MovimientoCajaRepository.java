package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {

    // Método para listar todos los movimientos de un turno específico (útil para el arqueo de caja)
    List<MovimientoCaja> findByTurnoCajaIdTurnoCaja(Long idTurnoCaja);
}
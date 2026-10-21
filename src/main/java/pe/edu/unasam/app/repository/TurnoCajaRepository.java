package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import pe.edu.unasam.app.entity.TurnoCaja;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Long> {

    // Si una caja tiene un turno donde el 'cierre' es NULL, significa que la caja está ABIERTA actualmente.
    boolean existsByCajaIdCajaAndCierreIsNull(String idCaja);

    // Turnos con su caja en una sola consulta (evita una consulta por turno)
    @Query("SELECT t FROM TurnoCaja t JOIN FETCH t.caja ORDER BY t.idTurnoCaja")
    List<TurnoCaja> listarConCaja();
}
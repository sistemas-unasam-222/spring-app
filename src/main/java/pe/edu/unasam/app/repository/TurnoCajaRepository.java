package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.TurnoCaja;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Long> {

    // Si una caja tiene un turno donde el 'cierre' es NULL, significa que la caja está ABIERTA actualmente.
    boolean existsByCajaIdCajaAndCierreIsNull(String idCaja);
}
package pe.edu.unasam.app.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import pe.edu.unasam.app.entity.TurnoCaja;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnoCajaRepository extends JpaRepository<TurnoCaja, Long> {

    // Si una caja tiene un turno donde el 'cierre' es NULL, significa que la caja está ABIERTA actualmente.
    boolean existsByCajaIdCajaAndCierreIsNull(String idCaja);

    // Una persona solo puede tener un turno abierto a la vez
    boolean existsByColaboradorIdterceroAndCierreIsNull(Long idColaborador);

    // Turno abierto de un colaborador (con su caja en la misma consulta)
    @Query("SELECT t FROM TurnoCaja t JOIN FETCH t.caja WHERE t.colaborador.idtercero = :idColaborador AND t.cierre IS NULL")
    Optional<TurnoCaja> turnoAbiertoDe(@Param("idColaborador") Long idColaborador);

    // SELECT ... FOR UPDATE del turno: el cierre espera a que termine una venta
    // o movimiento en curso (y viceversa), así nada entra después de calcular
    // lo esperado en caja
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TurnoCaja t WHERE t.idTurnoCaja = :id")
    Optional<TurnoCaja> bloquear(@Param("id") Long id);

    // Turnos cerrados abiertos entre dos momentos, con su caja y responsable en
    // una sola consulta. idColaborador null = de todos (solo el dueño).
    @Query("SELECT t FROM TurnoCaja t JOIN FETCH t.caja JOIN FETCH t.colaborador c JOIN FETCH c.tercero "
            + "WHERE t.cierre IS NOT NULL AND t.apertura >= :desde AND t.apertura < :hasta "
            + "AND (:idColaborador IS NULL OR c.idtercero = :idColaborador) ORDER BY t.apertura DESC")
    List<TurnoCaja> cerradosEntre(@Param("desde") OffsetDateTime desde, @Param("hasta") OffsetDateTime hasta,
                                  @Param("idColaborador") Long idColaborador);
}
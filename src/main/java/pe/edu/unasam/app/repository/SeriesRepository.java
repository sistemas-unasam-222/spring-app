package pe.edu.unasam.app.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import pe.edu.unasam.app.entity.Series;

import java.util.List;
import java.util.Optional;

public interface SeriesRepository extends JpaRepository<Series, Integer> {

    // Series con su tipo de comprobante en una sola consulta
    @Query("SELECT s FROM Series s JOIN FETCH s.tipoComprobante")
    List<Series> listarConTipo();

    Optional<Series> findBySerieIgnoreCase(String serie);
    boolean existsBySerieIgnoreCase(String serie);

    // SELECT ... FOR UPDATE: mientras una venta calcula su número, otra venta
    // de la misma serie espera (así no toman el mismo correlativo)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Series s JOIN FETCH s.tipoComprobante WHERE s.idSerie = :id")
    Optional<Series> bloquearParaNumerar(@Param("id") Integer id);
}
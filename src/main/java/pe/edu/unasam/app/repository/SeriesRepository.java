package pe.edu.unasam.app.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Series;

import java.util.List;
import java.util.Optional;

public interface SeriesRepository extends JpaRepository<Series, Integer> {

    // Series con su tipo de comprobante en una sola consulta
    @Query("SELECT s FROM Series s JOIN FETCH s.tipoComprobante")
    List<Series> listarConTipo();

    Optional<Series> findBySerieIgnoreCase(String serie);
    boolean existsBySerieIgnoreCase(String serie);
    List<Series> findByTipoComprobante_IdTipoComprobante(Integer idTipoComprobante);
}
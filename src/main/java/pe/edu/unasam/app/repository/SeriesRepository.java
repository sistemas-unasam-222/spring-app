package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Series;

import java.util.List;
import java.util.Optional;

public interface SeriesRepository extends JpaRepository<Series, Integer> {
    Optional<Series> findBySerieIgnoreCase(String serie);
    boolean existsBySerieIgnoreCase(String serie);
    List<Series> findByTipoComprobante_IdTipoComprobante(Integer idTipoComprobante);
}
package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.TipoComprobante;
import java.util.Optional;

public interface TipoComprobanteRepository extends JpaRepository<TipoComprobante, Integer> {
    Optional<TipoComprobante> findByTipoComprobanteIgnoreCase(String tipoComprobante);
    boolean existsByTipoComprobanteIgnoreCase(String tipoComprobante);
}
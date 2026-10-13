package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.TipoComprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TipoComprobanteRepository extends JpaRepository<TipoComprobante, Long> {
    Optional<TipoComprobante> findByTipoComprobanteIgnoreCase(String tipoComprobante);
    boolean existsByTipoComprobanteIgnoreCase(String tipoComprobante);
}
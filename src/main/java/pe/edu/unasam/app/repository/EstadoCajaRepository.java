package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.EstadoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EstadoCajaRepository extends JpaRepository<EstadoCaja, Long> {
    Optional<EstadoCaja> findByEstadoCajaIgnoreCase(String estadoCaja);
    boolean existsByEstadoCajaIgnoreCase(String estadoCaja);
}
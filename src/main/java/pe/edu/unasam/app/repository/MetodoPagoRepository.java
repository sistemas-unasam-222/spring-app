package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {
    Optional<MetodoPago> findByMetodoPagoIgnoreCase(String metodoPago);
    boolean existsByMetodoPagoIgnoreCase(String metodoPago);
}
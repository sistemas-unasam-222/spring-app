package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Compras;

public interface ComprasRepository extends JpaRepository<Compras, Long> {
}

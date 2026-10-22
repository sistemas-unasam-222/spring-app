package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Negocio;

public interface NegocioRepository extends JpaRepository<Negocio, Integer> {
}

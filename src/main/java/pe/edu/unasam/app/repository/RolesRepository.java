package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.MetodoPago;

public interface RolesRepository extends JpaRepository<MetodoPago, Long> {

}

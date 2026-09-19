package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.MetodoPago;
import pe.edu.unasam.app.entity.Roles;

public interface RolesRepository extends JpaRepository<Roles, Integer> {

}

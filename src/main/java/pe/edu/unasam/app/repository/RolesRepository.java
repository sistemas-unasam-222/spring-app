package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.MetodoPago;
import pe.edu.unasam.app.entity.Roles;

@Repository
public interface RolesRepository extends JpaRepository<Roles, Integer> {

}

package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Cargos;

@Repository
public interface CargosRepository extends JpaRepository<Cargos, Integer> {

    boolean existsByCargo(String cargo);

}

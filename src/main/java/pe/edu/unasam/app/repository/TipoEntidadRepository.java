package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.TipoEntidad;

@Repository
public interface TipoEntidadRepository extends JpaRepository<TipoEntidad, Integer> {

}

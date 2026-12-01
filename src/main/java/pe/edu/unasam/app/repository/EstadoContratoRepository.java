package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.EstadoContrato;
@Repository
public interface EstadoContratoRepository extends JpaRepository<EstadoContrato, Integer> {

    java.util.Optional<EstadoContrato> findByEstadoContratoIgnoreCase(String estadoContrato);

}

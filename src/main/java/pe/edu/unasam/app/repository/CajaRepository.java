package pe.edu.unasam.app.repository;

import pe.edu.unasam.app.entity.Caja;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CajaRepository extends JpaRepository<Caja, String> {
    boolean existsByNombreCajaIgnoreCase(String nombreCaja);
    boolean existsByNumero(Integer numero);
}
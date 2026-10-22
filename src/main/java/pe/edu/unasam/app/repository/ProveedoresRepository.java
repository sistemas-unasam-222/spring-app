package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Proveedores;

@Repository
public interface ProveedoresRepository extends JpaRepository<Proveedores, Long> {

    // Proveedores con su tercero (persona/empresa) en una sola consulta
    @Query("SELECT p FROM Proveedores p JOIN FETCH p.tercero")
    List<Proveedores> listarConTercero();

}

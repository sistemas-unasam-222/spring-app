package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Colaboradores;

@Repository
public interface ColaboradoresRepository extends JpaRepository<Colaboradores, Long> {

    // Colaboradores con su tercero (persona/empresa) en una sola consulta
    @Query("SELECT c FROM Colaboradores c JOIN FETCH c.tercero")
    List<Colaboradores> listarConTercero();

}

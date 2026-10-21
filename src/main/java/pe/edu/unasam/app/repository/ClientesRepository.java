package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Clientes;

@Repository
public interface ClientesRepository extends JpaRepository<Clientes, Long> {

    // Lista los clientes con su tercero (persona o empresa) en una sola consulta
    @Query("SELECT c FROM Clientes c JOIN FETCH c.tercero")
    List<Clientes> listarConTercero();
}

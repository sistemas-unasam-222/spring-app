package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Clientes;

@Repository
public interface ClientesRepository extends JpaRepository<Clientes, Long> {
}

package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Personas;

import java.util.Optional;


@Repository
public interface PersonaRepository extends JpaRepository<Personas, Long> {
    Optional<Personas> findByDni(String dni);

    boolean existsByDni(String dni);

}

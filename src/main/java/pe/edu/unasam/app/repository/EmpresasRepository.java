package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Empresas;

import java.util.Optional;

@Repository
public interface EmpresasRepository extends JpaRepository<Empresas, Long> {

    // buscar una empresa por ruc
    Optional<Empresas> findByRuc(String ruc);

    //Buscar ruc existente
    boolean existsByRuc(String ruc);

}

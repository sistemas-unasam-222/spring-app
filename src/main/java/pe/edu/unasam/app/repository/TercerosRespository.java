package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Terceros;

@Repository
public interface TercerosRespository extends JpaRepository<Terceros, Long> {

    boolean existsByCorreo(String correo);

}

package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Terceros;

@Repository
public interface TercerosRespository extends JpaRepository<Terceros, Long> {

    boolean existsByCorreo(String correo);

    // Lista los terceros con su tipo de entidad en una sola consulta
    @Query("SELECT t FROM Terceros t LEFT JOIN FETCH t.tipoEntidad")
    List<Terceros> listarConTipoEntidad();

}

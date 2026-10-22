package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Usuarios;

import java.util.Optional;

@Repository
public interface UsuariosRespository extends JpaRepository<Usuarios, Long> {

    Optional<Usuarios> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    // Lista los usuarios con su tercero y su rol en una sola consulta
    @Query("SELECT u FROM Usuarios u JOIN FETCH u.tercero LEFT JOIN FETCH u.rol")
    List<Usuarios> listarConRol();
}

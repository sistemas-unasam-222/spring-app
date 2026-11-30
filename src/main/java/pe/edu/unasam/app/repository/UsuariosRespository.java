package pe.edu.unasam.app.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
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

    // Estado del usuario (null si no existe). Se consulta en cada petición
    // con token, así que solo lee esa columna.
    @Query("SELECT u.activo FROM Usuarios u WHERE u.idtercero = :id")
    Optional<Boolean> estaActivo(@Param("id") Long id);

    // Usuarios habilitados con su rol (para no deshabilitar al último dueño)
    @Query("SELECT u FROM Usuarios u JOIN FETCH u.rol WHERE u.activo = true")
    List<Usuarios> listarActivosConRol();
}

package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Proveedores;

public interface ProveedoresRepository extends JpaRepository<Proveedores, Long> {
}

package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.CategoriaProductos;

public interface CategoriaProductosRepository  extends JpaRepository<CategoriaProductos, Long> {

}

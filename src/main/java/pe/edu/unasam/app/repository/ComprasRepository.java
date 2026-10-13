package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unasam.app.entity.Compras;

import java.time.LocalDate;
import java.util.List;

public interface ComprasRepository extends JpaRepository<Compras, Long>{

    List<Compras> findByProveedor_Idtercero(Long idproveedor);

    List<Compras> findByFechaBetween(LocalDate desde, LocalDate hasta);

}

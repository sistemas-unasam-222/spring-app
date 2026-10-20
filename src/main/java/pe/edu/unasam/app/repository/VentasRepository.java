package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unasam.app.entity.Ventas;

import java.util.List;
import java.util.Optional;

public interface VentasRepository extends JpaRepository<Ventas, Long> {

    // Obtiene el último número (como String de 8 dígitos) emitido para una serie específica
    @Query("SELECT MAX(v.numero) FROM Ventas v WHERE v.serie.idSerie = :idSerie")
    Optional<String> obtenerUltimoNumeroPorSerie(@Param("idSerie") Integer idSerie);

    // Verifica si ya existe la combinación de serie + número
    boolean existsBySerie_IdSerieAndNumero(Integer idSerie, String numero);

    // Lista las ventas desde la más reciente hasta la más antigua
    List<Ventas> findAllByOrderByIdVentaDesc();
}
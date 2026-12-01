package pe.edu.unasam.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.app.entity.Contratos;

import java.time.LocalDate;
import java.util.List;


@Repository
public interface ContratosRepository extends JpaRepository<Contratos, Long> {

    // Contratos con colaborador (y su tercero), cargo y estado en una consulta
    String CONSULTA_CONTRATO = "SELECT c FROM Contratos c JOIN FETCH c.colaborador col JOIN FETCH col.tercero "
            + "LEFT JOIN FETCH c.cargo LEFT JOIN FETCH c.estadoContrato ";

    @Query(CONSULTA_CONTRATO)
    List<Contratos> listarConDetalle();

    @Query(CONSULTA_CONTRATO + "WHERE col.idtercero = :idColaborador")
    List<Contratos> listarDeColaborador(@Param("idColaborador") Long idColaborador);

    // Contrato más reciente del colaborador (el que define su cargo y su estado)
    java.util.Optional<Contratos> findFirstByColaborador_IdterceroOrderByIdContratoDesc(Long idColaborador);


    /**
     * Verifica si el colaborador ya tiene un contrato ACTIVO.
     * Se considera ACTIVO si hoy está entre fechaInicio y fechaFin.
     * Ajusta el ID de estado_contrato ACTIVO (1) según tu catálogo.
     */
    @Query("""

            SELECT COUNT(c) > 0 FROM Contratos c
        WHERE c.colaborador.idtercero = :idtercero
          AND c.estadoContrato.idEstadoContrato = 1
          AND CURRENT_DATE BETWEEN c.fechaInicio AND c.fechaFin
        """)

    boolean existeContratoActivo(@Param("idtercero") Long idtercero);

    /**
     * Verifica solapamiento de fechas para evitar dos contratos superpuestos.
     * Solo cuentan los contratos activos (estado 1): uno finalizado antes de
     * tiempo no impide registrar el siguiente aunque sus fechas se crucen.
     */
    @Query("""
        SELECT COUNT(c) > 0 FROM Contratos c
        WHERE c.colaborador.idtercero = :idtercero
          AND c.idContrato <> :idExcluir
          AND c.estadoContrato.idEstadoContrato = 1
          AND (c.fechaInicio <= :fechaFin AND c.fechaFin >= :fechaInicio)
        """)
    boolean existeSolapamiento(
            @Param("idtercero") Long idtercero,
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            @Param("idExcluir") Long idExcluir
    );



}

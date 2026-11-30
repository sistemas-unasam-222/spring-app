package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaHistorialDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResponseDTO;
import java.time.LocalDate;
import java.util.List;

public interface TurnoCajaService {
    TurnoCajaResponseDTO crear(TurnoCajaRequestDTO request); // Apertura
    List<TurnoCajaHistorialDTO> historial(LocalDate desde, LocalDate hasta); // Turnos cerrados
    TurnoCajaResponseDTO actualizar(Long id, TurnoCajaUpdateRequestDTO request); // Cierre
    TurnoCajaResumenDTO resumen(Long id); // Datos para el arqueo
    TurnoCajaResponseDTO miTurnoAbierto(); // Turno abierto del usuario logueado (o null)
    void sincronizarEstadoCajas(); // Activo si tiene turno abierto, Cerrado si no (al arrancar)
}
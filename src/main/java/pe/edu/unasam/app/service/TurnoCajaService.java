package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.response.TurnoCajaResumenDTO;
import pe.edu.unasam.app.dto.request.TurnoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.TurnoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.TurnoCajaResponseDTO;
import java.util.List;

public interface TurnoCajaService {
    TurnoCajaResponseDTO crear(TurnoCajaRequestDTO request); // Apertura
    TurnoCajaResponseDTO obtenerPorId(Long id);
    List<TurnoCajaResponseDTO> listarTodos();
    TurnoCajaResponseDTO actualizar(Long id, TurnoCajaUpdateRequestDTO request); // Cierre
    TurnoCajaResumenDTO resumen(Long id); // Datos para el arqueo
    TurnoCajaResponseDTO miTurnoAbierto(); // Turno abierto del usuario logueado (o null)
}
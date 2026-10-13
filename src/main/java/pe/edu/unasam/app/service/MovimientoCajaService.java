package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.MovimientoCajaRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.MovimientoCajaUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoCajaResponseDTO;
import java.util.List;

public interface MovimientoCajaService {
    MovimientoCajaResponseDTO crear(MovimientoCajaRequestDTO request);
    MovimientoCajaResponseDTO obtenerPorId(Long id);
    List<MovimientoCajaResponseDTO> listarTodos();
    List<MovimientoCajaResponseDTO> listarPorTurno(Long idTurnoCaja);
    MovimientoCajaResponseDTO actualizar(Long id, MovimientoCajaUpdateRequestDTO request);

}
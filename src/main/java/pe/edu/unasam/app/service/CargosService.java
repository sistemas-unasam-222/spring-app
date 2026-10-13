package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.CargosDTO;

import java.util.List;

public interface CargosService {
    List<CargosDTO> traerCargos();
    CargosDTO crearCargos(CargosDTO cargosDto);
    CargosDTO actualizarCargos(Long id, CargosDTO cargosDto);
    void eliminarCargos(Long id);
}

package pe.edu.unasam.app.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.CargosDTO;
import pe.edu.unasam.app.repository.CargosRepository;
import pe.edu.unasam.app.service.CargosService;

import java.util.List;

@Service
public class CargosServiceImpl implements CargosService {
    @Autowired
    private CargosRepository cargosRepository;

    @Override
    public List<CargosDTO> traerCargos() {
        return List.of();
    }

    @Override
    public CargosDTO crearCargos(CargosDTO cargosDto) {
        return null;
    }

    @Override
    public CargosDTO actualizarCargos(Long id, CargosDTO cargosDto) {
        return null;
    }

    @Override
    public void eliminarCargos(Long id) {

    }
}

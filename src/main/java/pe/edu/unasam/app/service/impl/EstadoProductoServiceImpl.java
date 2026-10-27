package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.service.EstadoProductoService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EstadoProductoServiceImpl implements EstadoProductoService {

    private final EstadoProductoRepository estadoProductoRepository;

    @Override
    public List<EstadoProducto> listarEstadoProducto() {
        return estadoProductoRepository.findAll();
    }

}

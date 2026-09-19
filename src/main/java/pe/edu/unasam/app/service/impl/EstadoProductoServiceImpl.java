package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.service.EstadoProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EstadoProductoServiceImpl implements EstadoProductoService {

    private final EstadoProductoRepository estadoProductoRepository;

    @Override
    public EstadoProducto registrarEstadoProducto(EstadoProducto estadoProducto) {
        return estadoProductoRepository.save(estadoProducto);
    }

    @Override
    public List<EstadoProducto> listarEstadoProducto() {
        return estadoProductoRepository.findAll();
    }

    @Override
    public Optional<EstadoProducto> buscarEstadoProductoPorNombre(String nombre) {
        return estadoProductoRepository.findByEstadoProducto(nombre);
    }

    @Override
    public Optional<EstadoProducto> buscarEstadoProductoPorId(Integer idEstadoProducoto) {
        return estadoProductoRepository.findById(idEstadoProducoto);
    }

    @Override
    public EstadoProducto actualizarEstadoProducto(Integer idEstadoProducto, EstadoProducto estadoProducto) {
        return estadoProductoRepository.findById(idEstadoProducto)
                .map(existente -> {
                    existente.setEstadoProducto(estadoProducto.getEstadoProducto());
                    return estadoProductoRepository.save(existente);
                })
                .orElseThrow(() -> new RuntimeException("Estado no encontrado con id: " + idEstadoProducto));
    }
}

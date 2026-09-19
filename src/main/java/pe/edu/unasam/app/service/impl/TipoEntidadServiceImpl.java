package pe.edu.unasam.app.service.impl;

import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.TipoEntidad;
import pe.edu.unasam.app.repository.TipoEntidadRepository;
import pe.edu.unasam.app.service.TipoEntidadService;

import java.util.List;

@Service
public class TipoEntidadServiceImpl implements TipoEntidadService {
    private final TipoEntidadRepository tipoEntidadRepository;

    public TipoEntidadServiceImpl(TipoEntidadRepository tipoEntidadRepository) {
        this.tipoEntidadRepository = tipoEntidadRepository;
    }

    @Override
    public TipoEntidad registrarTipoEntidad(TipoEntidad tipoEntidad) {
        return tipoEntidadRepository.save(tipoEntidad);
    }

    @Override
    public List<TipoEntidad> listarTipoEntidad() {
        return tipoEntidadRepository.findAll();
    }

    @Override
    public TipoEntidad actualizarTipoEntidad(Integer idTipoEntidad, TipoEntidad tipoEntidad) {
        return tipoEntidadRepository.findById(idTipoEntidad)
                .map(existente -> {
                    existente.setTipoEntidad(tipoEntidad.getTipoEntidad());
                    return tipoEntidadRepository.save(existente);
                })
                .orElseThrow(() -> new RuntimeException("Tipo de entidad no encontrado con id: " + idTipoEntidad));
    }
}

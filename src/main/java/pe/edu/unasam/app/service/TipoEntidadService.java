package pe.edu.unasam.app.service;

import pe.edu.unasam.app.entity.TipoEntidad;

import java.util.List;
import java.util.Optional;

public interface TipoEntidadService {

    TipoEntidad registrarTipoEntidad(TipoEntidad tipoEntidad);

    List<TipoEntidad> listarTipoEntidad();

    TipoEntidad actualizarTipoEntidad(Integer idTipoEntidad, TipoEntidad tipoEntidad);
}

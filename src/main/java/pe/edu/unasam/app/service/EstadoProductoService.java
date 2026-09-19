package pe.edu.unasam.app.service;


import pe.edu.unasam.app.entity.EstadoProducto;

import java.util.List;
import java.util.Optional;

public interface EstadoProductoService {

    EstadoProducto registrarEstadoProducto(EstadoProducto estadoProducto);

    List<EstadoProducto> listarEstadoProducto();

    Optional<EstadoProducto> buscarEstadoProductoPorNombre(String nombre);

    Optional<EstadoProducto> buscarEstadoProductoPorId(Integer idEstadoProducoto);

    EstadoProducto actualizarEstadoProducto(Integer idEstadoProducto, EstadoProducto estadoProducto);


}

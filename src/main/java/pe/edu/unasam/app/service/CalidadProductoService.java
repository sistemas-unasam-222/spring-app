package pe.edu.unasam.app.service;

import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.repository.CalidadProductoRepository;

import java.util.List;
import java.util.Optional;

public interface CalidadProductoService {

    CalidadProducto registrarCalidadProducto(CalidadProducto calidadProducto);

    List<CalidadProducto> listarCalidadProducto();

    Optional<CalidadProducto> buscarCalidadProductoPorNombre(String nombre);

    Optional<CalidadProducto> buscarCalidadProductoPorId(Integer idCalidadProducto);

    CalidadProducto actualizarCalidadProducto(Integer idCalidadProducto, CalidadProducto calidadProducto);
}

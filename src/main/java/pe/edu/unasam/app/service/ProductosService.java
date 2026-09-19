package pe.edu.unasam.app.service;

import pe.edu.unasam.app.entity.Productos;

import java.util.List;
import java.util.Optional;

public interface ProductosService {

    Productos registrarProducto(Productos productos);

    List<Productos> listarProductos();

    Optional<Productos> buscarProductoPorNombre(String nombre);

    Optional<Productos> buscarProductoPorId(Long idProducto);

    Productos actualizarProducto(Long idProducto, Productos productos);
}

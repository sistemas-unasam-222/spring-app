package pe.edu.unasam.app.service;

import pe.edu.unasam.app.entity.CategoriaProductos;

import java.util.List;
import java.util.Optional;

public interface CategoriaProductosService {

    CategoriaProductos registrarCategoriaProductos(CategoriaProductos categoriaProductos);

    List<CategoriaProductos> listarCategoriaProductos();

    Optional<CategoriaProductos> buscarCategoriaProductoPorNombre(String nombre);

    Optional<CategoriaProductos> buscarCategoriaProductoPorId(Integer idcaategoriaProducto);


    CategoriaProductos actualizarCategoriaProductos(Integer idCategoriaProducto, CategoriaProductos categoriaProductos);
}

package pe.edu.unasam.app.service;

import pe.edu.unasam.app.entity.CategoriaProductos;

import java.util.List;

public interface CategoriaProductosService {

    CategoriaProductos registrarCategoriaProductos(CategoriaProductos categoriaProductos);

    List<CategoriaProductos> listarCategoriaProductos();


}

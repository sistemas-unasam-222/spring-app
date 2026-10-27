package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.service.CategoriaProductosService;

import java.util.List;

@Service
@RequiredArgsConstructor

public class CategoriaProductosServiceImpl implements CategoriaProductosService {

    private final CategoriaProductosRepository categoriaProductosRepository;

    @Override
    public CategoriaProductos registrarCategoriaProductos(CategoriaProductos categoriaProductos) {
        return categoriaProductosRepository.save(categoriaProductos);
    }

    @Override
    public List<CategoriaProductos> listarCategoriaProductos() {
        return categoriaProductosRepository.findAll();
    }

}

package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.service.CategoriaProductosService;

import java.util.List;
import java.util.Optional;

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

    @Override
    public Optional<CategoriaProductos> buscarCategoriaProductoPorNombre(String nombre) {
        return categoriaProductosRepository.findByCategoriaProducto(nombre);
    }

    @Override
    public Optional<CategoriaProductos> buscarCategoriaProductoPorId(Integer idCategoriaProducto) {
        return categoriaProductosRepository.findById(idCategoriaProducto);
    }

    @Override
    public CategoriaProductos actualizarCategoriaProductos(Integer idCategoriaProducto, CategoriaProductos categoriaProductos) {
        return categoriaProductosRepository.findById(idCategoriaProducto)
                .map(existente -> {
                    existente.setCategoriaProducto(categoriaProductos.getCategoriaProducto());
                    return categoriaProductosRepository.save(existente);
                })
                .orElseThrow(() -> new RuntimeException(
                        "Categoría no encontrada con id: " + idCategoriaProducto));
    }
}

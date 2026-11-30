package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.service.CategoriaProductosService;

import java.util.List;

@Service
@RequiredArgsConstructor

public class CategoriaProductosServiceImpl implements CategoriaProductosService {

    private final CategoriaProductosRepository categoriaProductosRepository;

    // Siempre crea una categoría nueva: se ignora cualquier id que venga en el
    // cuerpo (si no, save() sobrescribiría una existente). Nombre obligatorio,
    // sin espacios sobrantes y sin repetir (sin importar mayúsculas).
    @Override
    public CategoriaProductos registrarCategoriaProductos(CategoriaProductos categoriaProductos) {
        String nombre = categoriaProductos.getCategoriaProducto() == null
                ? "" : categoriaProductos.getCategoriaProducto().trim();
        if (nombre.isEmpty())
            throw new ReglaDeNegocioExeption("El nombre de la categoría es obligatorio.");
        if (nombre.length() > 100)
            throw new ReglaDeNegocioExeption("El nombre de la categoría no puede superar los 100 caracteres.");
        if (categoriaProductosRepository.existsByCategoriaProductoIgnoreCase(nombre))
            throw new RecursoDuplicadoExeption("La categoría '" + nombre + "' ya existe.");

        CategoriaProductos nueva = new CategoriaProductos();
        nueva.setCategoriaProducto(nombre);
        return categoriaProductosRepository.save(nueva);
    }

    @Override
    public List<CategoriaProductos> listarCategoriaProductos() {
        return categoriaProductosRepository.findAll();
    }

}

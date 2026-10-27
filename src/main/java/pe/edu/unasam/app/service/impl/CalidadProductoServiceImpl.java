package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.repository.CalidadProductoRepository;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.service.CalidadProductoService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CalidadProductoServiceImpl implements CalidadProductoService {


    private final CalidadProductoRepository calidadProductoRepository;
    private final CategoriaProductosRepository categoriaProductosRepository;


    @Override
    public List<CalidadProducto> listarCalidadProducto() {
        return calidadProductoRepository.findAll();
    }

}

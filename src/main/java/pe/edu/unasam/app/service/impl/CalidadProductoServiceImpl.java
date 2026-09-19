package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.repository.CalidadProductoRepository;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.service.CalidadProductoService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CalidadProductoServiceImpl implements CalidadProductoService {


    private final CalidadProductoRepository calidadProductoRepository;
    private final CategoriaProductosRepository categoriaProductosRepository;


    @Override
    public CalidadProducto registrarCalidadProducto(CalidadProducto calidadProducto) {
        return calidadProductoRepository.save(calidadProducto);
    }

    @Override
    public List<CalidadProducto> listarCalidadProducto() {
        return calidadProductoRepository.findAll();
    }

    @Override
    public Optional<CalidadProducto> buscarCalidadProductoPorNombre(String nombre) {
        return calidadProductoRepository.findByCalidadProducto(nombre);
    }

    @Override
    public Optional<CalidadProducto> buscarCalidadProductoPorId(Integer idCalidadProducto) {
        return calidadProductoRepository.findById(idCalidadProducto);
    }

    @Override
    public CalidadProducto actualizarCalidadProducto(Integer idCalidadProducto, CalidadProducto calidadProducto) {
        return calidadProductoRepository.findById(idCalidadProducto)
                .map(existente ->{
                    existente.setCalidadProducto(calidadProducto.getCalidadProducto());
                    return calidadProductoRepository.save(existente);
                })
                .orElseThrow(() -> new RuntimeException("Calidad no encontrada con su id: " + idCalidadProducto));
    }
}

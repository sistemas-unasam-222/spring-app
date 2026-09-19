package pe.edu.unasam.app.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductosServiceImpl implements ProductosService {

    private final ProductosRepository productosRepository;

    @Override
    public Productos registrarProducto(Productos productos) {
        return productosRepository.save(productos);
    }

    @Override
    public List<Productos> listarProductos() {
        return productosRepository.findAll();
    }

    @Override
    public Optional<Productos> buscarProductoPorNombre(String nombre) {
        return productosRepository.findByNombreProducto(nombre);
    }

    @Override
    public Optional<Productos> buscarProductoPorId(Long idProducto) {
        return productosRepository.findById(idProducto);
    }

    @Override
    public Productos actualizarProducto(Long idProducto, Productos productos) {
        return productosRepository.findById(idProducto)
                .map(existente -> {
                    existente.setNombreProducto(productos.getNombreProducto());
                    existente.setPrecioCompra(productos.getPrecioCompra());
                    existente.setPrecioVenta(productos.getPrecioVenta());
                    existente.setStockMinimo(productos.getStockMinimo());
                    existente.setEstadoProducto(productos.getEstadoProducto());
                    existente.setCategoriaProducto(productos.getCategoriaProducto());
                    existente.setCalidadProducto(productos.getCalidadProducto());
                    return productosRepository.save(existente);
                })
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + idProducto));
    }
}
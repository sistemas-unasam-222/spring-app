package pe.edu.unasam.app.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.repository.CalidadProductoRepository;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductosServiceImpl implements ProductosService {

    private final ProductosRepository productoRepository;
    private final CategoriaProductosRepository categoriaRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final CalidadProductoRepository calidadProductoRepository;

    @Override
    @Transactional
    public ProductosResponseDTO registrarProducto(ProductosRequestDTO request) {

        // 1. Validar que el código/SKU (VARCHAR 8) no esté duplicado
        if (productoRepository.existsById(request.getIdProducto())) {
            throw new RuntimeException("El producto con el código '" + request.getIdProducto() + "' ya existe.");
        }

        // 2. Validar integridad referencial
        CategoriaProductos categoria = categoriaRepository.findById(Math.toIntExact(request.getIdCategoriaProducto()))
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        EstadoProducto estado = estadoProductoRepository.findById(Math.toIntExact(request.getIdEstadoProducto()))
                .orElseThrow(() -> new RuntimeException("Estado de producto no encontrado"));
        CalidadProducto calidad = calidadProductoRepository.findById(Math.toIntExact(request.getIdCalidadProducto()))
                .orElseThrow(() -> new RuntimeException("Calidad de producto no encontrada"));

        // 3. Mapear de DTO a Entidad (con setters tradicionales para compatibilidad con JPA)
        Productos producto = new Productos();
        producto.setId(request.getIdProducto());
        producto.setNombreProducto(request.getNombreProducto());
        producto.setPrecioCompra(request.getPrecioCompra());
        producto.setPrecioVenta(request.getPrecioVenta());
        producto.setStockActual(request.getStockActual());
        producto.setStockMinimo(request.getStockMinimo());

        producto.setCategoriaProductos(categoria);
        producto.setEstadoProducto(estado);
        producto.setCalidadProducto(calidad);

        // 4. Guardar en BD
        Productos guardado = productoRepository.save(producto);

        // 5. Retornar DTO inmutable
        return mapearAResponseDTO(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductosResponseDTO buscarProductoPorId(String idProducto) {
        Productos producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new RuntimeException("Producto con código '" + idProducto + "' no encontrado."));
        return mapearAResponseDTO(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductosResponseDTO buscarProductoPorNombre(String nombre) {
        // Llama al nuevo método que agregamos en el Repositorio
        Productos producto = productoRepository.findByNombreProducto(nombre)
                .orElseThrow(() -> new RuntimeException("No se encontró ningún producto con el nombre: " + nombre));
        return mapearAResponseDTO(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductosResponseDTO> listarProductos() {
        return productoRepository.findAll().stream()
                .map(this::mapearAResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductosResponseDTO actualizarProducto(String id, ProductosRequestDTO request) {

        // 1. Buscar existencia por el ID de la URL
        Productos productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto con código '" + id + "' no encontrado."));

        // 2. Validar nuevas llaves foráneas
        CategoriaProductos categoria = categoriaRepository.findById(Math.toIntExact(request.getIdCategoriaProducto()))
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada"));
        EstadoProducto estado = estadoProductoRepository.findById(Math.toIntExact(request.getIdEstadoProducto()))
                .orElseThrow(() -> new RuntimeException("Estado de producto no encontrado"));
        CalidadProducto calidad = calidadProductoRepository.findById(Math.toIntExact(request.getIdCalidadProducto()))
                .orElseThrow(() -> new RuntimeException("Calidad de producto no encontrada"));

        // 3. Actualizar datos (Se ignora el request.getIdProducto() por seguridad, se usa el de la BD)
        productoExistente.setNombreProducto(request.getNombreProducto());
        productoExistente.setPrecioCompra(request.getPrecioCompra());
        productoExistente.setPrecioVenta(request.getPrecioVenta());
        productoExistente.setStockActual(request.getStockActual());
        productoExistente.setStockMinimo(request.getStockMinimo());

        productoExistente.setCategoriaProductos(categoria);
        productoExistente.setEstadoProducto(estado);
        productoExistente.setCalidadProducto(calidad);

        // 4. Guardar y retornar
        Productos actualizado = productoRepository.save(productoExistente);
        return mapearAResponseDTO(actualizado);
    }

    // =========================================================================
    // MAPPER FLUÍDO USANDO EL PATRÓN BUILDER (@Builder)
    // =========================================================================
    private ProductosResponseDTO mapearAResponseDTO(Productos producto) {
        return ProductosResponseDTO.builder()
                .idProducto(producto.getId())
                .nombreProducto(producto.getNombreProducto())
                .precioCompra(producto.getPrecioCompra())
                .precioVenta(producto.getPrecioVenta())
                .stockActual(producto.getStockActual())
                .stockMinimo(producto.getStockMinimo())
                // Aplanamiento de catálogos
                .categoria(producto.getCategoriaProductos().getCategoriaProducto())
                .estado(producto.getEstadoProducto().getEstadoProducto())
                .calidad(producto.getCalidadProducto().getCalidadProducto())
                .build();
    }
}
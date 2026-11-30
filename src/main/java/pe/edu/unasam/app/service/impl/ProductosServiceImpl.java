package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.dto.response.ProductoVentaDTO;
import pe.edu.unasam.app.service.KardexService;
import pe.edu.unasam.app.entity.MovimientoInventario;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ProductosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ProductosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ProductoTiendaDTO;
import pe.edu.unasam.app.dto.response.ProductosResponseDTO;
import pe.edu.unasam.app.entity.CalidadProducto;
import pe.edu.unasam.app.entity.CategoriaProductos;
import pe.edu.unasam.app.entity.EstadoProducto;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.util.Estados;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.CalidadProductoRepository;
import pe.edu.unasam.app.repository.CategoriaProductosRepository;
import pe.edu.unasam.app.repository.EstadoProductoRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.service.ProductosService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductosServiceImpl implements ProductosService {

    private final ProductosRepository productosRepository;
    private final CategoriaProductosRepository categoriaProductosRepository;
    private final EstadoProductoRepository estadoProductoRepository;
    private final CalidadProductoRepository calidadProductoRepository;
    private final KardexService kardexService;

    @Override
    public ProductosResponseDTO registrar(ProductosRequestDTO dto) {

        // 🔑 Validar ID duplicado
        if (productosRepository.existsByIdproducto(dto.getIdproducto()))
            throw new RecursoDuplicadoExeption("Ya existe un producto con ID: " + dto.getIdproducto());

        if (productosRepository.existsByNombreProducto(dto.getNombreProducto()))
            throw new RecursoDuplicadoExeption("Ya existe un producto con nombre: " + dto.getNombreProducto());

        CategoriaProductos cat = categoriaProductosRepository.findById(dto.getIdCategoriaProducto())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Categoría no encontrada"));
        EstadoProducto est = estadoProductoRepository.findById(dto.getIdEstadoProducto())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Estado no encontrado"));
        CalidadProducto cal = calidadProductoRepository.findById(dto.getIdCalidadProducto())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Calidad no encontrada"));

        Productos p = Productos.builder()
                .idproducto(dto.getIdproducto())    // 🔑 el cliente lo provee
                .nombreProducto(dto.getNombreProducto())
                .precioCompra(dto.getPrecioCompra())
                .precioVenta(dto.getPrecioVenta())
                .stockMinimo(dto.getStockMinimo())
                .stockActual(dto.getStockActual() != null ? dto.getStockActual() : 0)
                .categoriaProducto(cat)
                .estadoProducto(est)
                .calidadProducto(cal)
                .build();

        Productos guardado = productosRepository.save(p);
        // Kardex: el stock con el que se registra el producto
        kardexService.registrar(guardado, MovimientoInventario.INICIAL, guardado.getStockActual(),
                null, "Stock inicial al registrar el producto", null, null);
        return toResponse(guardado);
    }

    @Override
    public ProductosResponseDTO obtener(String id) {   // 🔑 String
        return toResponse(productosRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Producto no encontrado: " + id)));
    }

    @Override
    public List<ProductosResponseDTO> listar() {
        return productosRepository.listarConDetalle().stream().map(this::toResponse).toList();
    }

    // Un producto deshabilitado no aparece para vender ni en la tienda
    private static boolean seOfrece(Productos p) {
        return p.getEstadoProducto() == null || !Estados.productoDeshabilitado(p.getEstadoProducto().getEstadoProducto());
    }

    @Override
    public List<ProductoVentaDTO> listarParaVenta() {
        return productosRepository.listarConDetalle().stream()
                .filter(ProductosServiceImpl::seOfrece)
                .map(p -> ProductoVentaDTO.builder()
                        .idproducto(p.getIdproducto())
                        .nombreProducto(p.getNombreProducto())
                        .imagen(p.getImagenUrl())
                        .precioVenta(p.getPrecioVenta())
                        .stockActual(p.getStockActual())
                        .categoriaProducto(p.getCategoriaProducto() != null ? p.getCategoriaProducto().getCategoriaProducto() : null)
                        .calidadProducto(p.getCalidadProducto() != null ? p.getCalidadProducto().getCalidadProducto() : null)
                        .estadoProducto(p.getEstadoProducto() != null ? p.getEstadoProducto().getEstadoProducto() : null)
                        .necesitaReposicion(p.necesitaReposicion())
                        .build())
                .toList();
    }

    @Override
    public List<ProductoTiendaDTO> listarParaTienda() {
        return productosRepository.listarConDetalle().stream()
                .filter(ProductosServiceImpl::seOfrece)
                .map(p -> ProductoTiendaDTO.builder()
                        .idproducto(p.getIdproducto())
                        .nombreProducto(p.getNombreProducto())
                        .imagen(p.getImagenUrl())
                        .precioVenta(p.getPrecioVenta())
                        .stockActual(p.getStockActual())
                        .categoriaProducto(p.getCategoriaProducto() != null ? p.getCategoriaProducto().getCategoriaProducto() : null)
                        .calidadProducto(p.getCalidadProducto() != null ? p.getCalidadProducto().getCalidadProducto() : null)
                        .estadoProducto(p.getEstadoProducto() != null ? p.getEstadoProducto().getEstadoProducto() : null)
                        .build())
                .toList();
    }

    @Override
    public ProductosResponseDTO actualizar(String id, ProductosUpdateRequestDTO dto) {  // 🔑 String
        Productos p = productosRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Producto no encontrado: " + id));

        if (dto.getNombreProducto() != null) {
            String nombre = dto.getNombreProducto().trim();
            if (nombre.isEmpty())
                throw new ReglaDeNegocioExeption("El nombre del producto no puede quedar vacío.");
            // MySQL compara sin distinguir mayúsculas: cambiar solo mayúsculas
            // del propio nombre no es un duplicado
            if (!p.getNombreProducto().equalsIgnoreCase(nombre) && productosRepository.existsByNombreProducto(nombre))
                throw new RecursoDuplicadoExeption("Ya existe un producto con nombre: " + nombre);
            p.setNombreProducto(nombre);
        }
        if (dto.getPrecioCompra() != null) p.setPrecioCompra(dto.getPrecioCompra());
        if (dto.getPrecioVenta() != null) p.setPrecioVenta(dto.getPrecioVenta());
        if (dto.getStockMinimo() != null) p.setStockMinimo(dto.getStockMinimo());

        if (dto.getIdCategoriaProducto() != null) {
            p.setCategoriaProducto(categoriaProductosRepository.findById(dto.getIdCategoriaProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Categoría no encontrada")));
        }
        if (dto.getIdEstadoProducto() != null) {
            p.setEstadoProducto(estadoProductoRepository.findById(dto.getIdEstadoProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Estado no encontrado")));
        }
        if (dto.getIdCalidadProducto() != null) {
            p.setCalidadProducto(calidadProductoRepository.findById(dto.getIdCalidadProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Calidad no encontrada")));
        }

        return toResponse(productosRepository.save(p));
    }

    // Mapper
    private ProductosResponseDTO toResponse(Productos p) {
        boolean alerta = p.necesitaReposicion();
        return ProductosResponseDTO.builder()
                .idproducto(p.getIdproducto())
                .nombreProducto(p.getNombreProducto())
                .imagen(p.getImagenUrl())
                .precioCompra(p.getPrecioCompra())
                .precioVenta(p.getPrecioVenta())
                .stockMinimo(p.getStockMinimo())
                .stockActual(p.getStockActual())
                .categoriaProducto(p.getCategoriaProducto() != null ? p.getCategoriaProducto().getCategoriaProducto() : null)
                .idCategoriaProducto(p.getCategoriaProducto() != null ? p.getCategoriaProducto().getIdCategoriaProducto() : null)
                .estadoProducto(p.getEstadoProducto() != null ? p.getEstadoProducto().getEstadoProducto() : null)
                .idEstadoProducto(p.getEstadoProducto() != null ? p.getEstadoProducto().getIdEstadoProducto() : null)
                .calidadProducto(p.getCalidadProducto() != null ? p.getCalidadProducto().getCalidadProducto() : null)
                .idCalidadProducto(p.getCalidadProducto() != null ? p.getCalidadProducto().getIdCalidadProducto() : null)
                .necesitaReposicion(alerta)
                .mensajeAlerta(alerta ? "REPONER STOCK" : "OK")
                .build();
    }


}
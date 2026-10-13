package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.CompraRequestDTO;
import pe.edu.unasam.app.dto.request.DetalleCompraRequestDTO;
import pe.edu.unasam.app.dto.response.CompraResponseDTO;
import pe.edu.unasam.app.dto.response.DetalleCompraResponseDTO;
import pe.edu.unasam.app.entity.Compras;
import pe.edu.unasam.app.entity.DetalleCompras;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.entity.Proveedores;
import pe.edu.unasam.app.repository.ComprasRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.repository.ProveedoresRepository;
import pe.edu.unasam.app.service.CompraService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompraServiceImpl implements CompraService {

    private final ComprasRepository compraRepository;
    private final ProveedoresRepository proveedorRepository;
    private final ProductosRepository productoRepository;

    private static final BigDecimal PORCENTAJE_IGV = new BigDecimal("0.18");

    @Override
    @Transactional // Vital: Si falla el guardado, no se altera el stock de los productos.
    public CompraResponseDTO registrarCompra(CompraRequestDTO request) {

        // 1. Validar Proveedor
        Proveedores proveedor = proveedorRepository.findById(request.getIdProveedor())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado."));

        // 2. Cabecera de Compra
        Compras compra = new Compras();
        compra.setProveedor(proveedor);
        compra.setFecha(LocalDate.now());

        BigDecimal totalCompra = BigDecimal.ZERO;
        List<DetalleCompras> detalles = new ArrayList<>();

        // 3. Procesar Detalles y ACTUALIZAR STOCK
        for (DetalleCompraRequestDTO detDTO : request.getDetalles()) {
            Productos producto = productoRepository.findById(detDTO.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto con código '" + detDTO.getIdProducto() + "' no encontrado."));

            // --- LÓGICA DE NEGOCIO: INCREMENTAR INVENTARIO ---
            producto.setStockActual(producto.getStockActual() + detDTO.getCantidad());
            // Guardamos el producto con su nuevo stock
            productoRepository.save(producto);

            // Cálculos
            BigDecimal cantidad = new BigDecimal(detDTO.getCantidad());
            BigDecimal totalDetalle = detDTO.getPrecioUnitario().multiply(cantidad);
            totalCompra = totalCompra.add(totalDetalle);

            // Mapeo a Entidad
            DetalleCompras detalleCompra = new DetalleCompras();
            detalleCompra.setProducto(producto);
            detalleCompra.setCantidad(detDTO.getCantidad());
            detalleCompra.setPrecioUnitario(detDTO.getPrecioUnitario());
            detalleCompra.setTotal(totalDetalle);
            detalleCompra.setCompra(compra); // Relación bidireccional

            detalles.add(detalleCompra);
        }

        // 4. Calcular IGV (Asumiendo que los precios de compra ya incluyen IGV)
        BigDecimal divisorIgv = BigDecimal.ONE.add(PORCENTAJE_IGV);
        BigDecimal subTotalReal = totalCompra.divide(divisorIgv, 2, RoundingMode.HALF_UP);
        BigDecimal igvCalculado = totalCompra.subtract(subTotalReal);

        compra.setSubTotal(subTotalReal);
        compra.setIgv(igvCalculado);
        compra.setTotal(totalCompra);

        // 5. Guardar Compra
        Compras compraGuardada = compraRepository.save(compra);

        return mapearACompraResponseDTO(compraGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public CompraResponseDTO obtenerPorId(Long id) {
        Compras compra = compraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada con ID: " + id));
        return mapearACompraResponseDTO(compra);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompraResponseDTO> listarTodas() {
        return compraRepository.findAll().stream()
                .map(this::mapearACompraResponseDTO)
                .collect(Collectors.toList());
    }

    // --- MAPPER CON BUILDER ---
    private CompraResponseDTO mapearACompraResponseDTO(Compras compra) {

        List<DetalleCompraResponseDTO> detallesDTO = compra.getDetalles().stream()
                .map(detalle -> DetalleCompraResponseDTO.builder()
                        .idProducto(detalle.getProducto().getId())
                        .nombreProducto(detalle.getProducto().getNombreProducto())
                        .cantidad(detalle.getCantidad())
                        .precioUnitario(detalle.getPrecioUnitario())
                        .total(detalle.getTotal())
                        .build()
                ).collect(Collectors.toList());

        return CompraResponseDTO.builder()
                .idCompra(compra.getId())
                .fecha(compra.getFecha())
                .proveedorId(compra.getProveedor().getIdtercero().toString())
                .subTotal(compra.getSubTotal())
                .igv(compra.getIgv())
                .total(compra.getTotal())
                .detalles(detallesDTO)
                .build();
    }
}

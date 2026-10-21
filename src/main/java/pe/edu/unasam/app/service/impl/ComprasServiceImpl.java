package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.service.KardexService;
import pe.edu.unasam.app.entity.MovimientoInventario;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.request.DetalleCompraRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;
import pe.edu.unasam.app.dto.response.DetalleCompraResponseDTO;
import pe.edu.unasam.app.entity.*;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.repository.ComprasRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.repository.ProveedoresRepository;
import pe.edu.unasam.app.service.ComprasService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ComprasServiceImpl implements ComprasService {

    private final ComprasRepository comprasRepository;
    private final ProductosRepository productosRepository;
    private final ProveedoresRepository proveedoresRepository;
    private final KardexService kardexService;

    private static final BigDecimal IGV_RATE = new BigDecimal("0.18");

    @Override
    public ComprasResponseDTO registrar(ComprasRequestDTO dto) {

        // 1. Validar proveedor
        Proveedores proveedor = proveedoresRepository.findById(dto.getIdProveedor())
                .orElseThrow(() -> new RecursoNoEncontradoExeption(
                        "Proveedor no encontrado: " + dto.getIdProveedor()));

        // 2. Crear la compra
        Compras compra = Compras.builder()
                .fecha(dto.getFecha())
                .proveedor(proveedor)
                .build();

        BigDecimal subTotal = BigDecimal.ZERO;
        List<DetalleCompras> detalles = new ArrayList<>();

        // 3. Procesar cada detalle
        for (DetalleCompraRequestDTO d : dto.getDetalles()) {
            Productos producto = productosRepository.findById(d.getIdProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption(
                            "Producto no encontrado: " + d.getIdProducto()));

            BigDecimal totalLinea = d.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(d.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleCompras detalle = DetalleCompras.builder()
                    .compra(compra)
                    .producto(producto)
                    .cantidad(d.getCantidad())
                    .precioUnitario(d.getPrecioUnitario())
                    .total(totalLinea)
                    .build();

            detalles.add(detalle);
            subTotal = subTotal.add(totalLinea);

            producto.incrementarStock(d.getCantidad());
            producto.setPrecioCompra(d.getPrecioUnitario());
            productosRepository.save(producto);
        }

        BigDecimal igv = subTotal.multiply(IGV_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subTotal.add(igv);

        compra.setSubTotal(subTotal);
        compra.setIgv(igv);
        compra.setTotal(total);
        compra.setDetalles(detalles);

        Compras guardada = comprasRepository.save(compra);

        // Kardex: una entrada por cada producto comprado
        for (DetalleCompras d : guardada.getDetalles()) {
            kardexService.registrar(d.getProducto(), MovimientoInventario.COMPRA, d.getCantidad(),
                    "Compra #" + guardada.getIdcompra(), null, null, guardada.getIdcompra());
        }
        return toResponse(guardada);
    }

    @Override
    public ComprasResponseDTO obtener(Long id) {
        return toResponse(comprasRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Compra no encontrada: " + id)));
    }

    @Override
    public List<ComprasResponseDTO> listar() {
        return comprasRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<ComprasResponseDTO> listarPorProveedor(Long idproveedor) {
        return comprasRepository.findByProveedor_Idtercero(idproveedor).stream()
                .map(this::toResponse).toList();
    }

    @Override
    public List<ComprasResponseDTO> listarPorRango(LocalDate desde, LocalDate hasta) {
        return comprasRepository.findByFechaBetween(desde, hasta).stream()
                .map(this::toResponse).toList();
    }

    // ============================================================
    // MAPPER
    // ============================================================
    private ComprasResponseDTO toResponse(Compras c) {
        Proveedores prov = (Proveedores) Hibernate.unproxy(c.getProveedor());
        Terceros t = (Terceros) Hibernate.unproxy(prov.getTercero());

        String razonSocial = t instanceof Empresas e ? e.getRazonSocial()
                : (t instanceof Personas p ? p.getNombres() + " " + p.getApellidoPa() : "");

        List<DetalleCompraResponseDTO> dets = c.getDetalles().stream()
                .map(this::toDetalleResponse).toList();

        return ComprasResponseDTO.builder()
                .idcompra(c.getIdcompra())
                .fecha(c.getFecha())
                .subTotal(c.getSubTotal())
                .igv(c.getIgv())
                .total(c.getTotal())
                .idProveedor(prov.getIdtercero())
                .razonSocialProveedor(razonSocial)
                .detalles(dets)
                .build();
    }

    private DetalleCompraResponseDTO toDetalleResponse(DetalleCompras d) {
        Productos p = (Productos) Hibernate.unproxy(d.getProducto());
        return DetalleCompraResponseDTO.builder()
                .iddetalleCompra(d.getIddetalleCompra())
                .idProducto(p.getIdproducto())
                .nombreProducto(p.getNombreProducto())
                .cantidad(d.getCantidad())
                .precioUnitario(d.getPrecioUnitario())
                .total(d.getTotal())
                .stockActualDespues(p.getStockActual())
                .build();
    }

}
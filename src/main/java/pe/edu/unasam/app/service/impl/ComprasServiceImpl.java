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
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.ComprasRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.repository.ProveedoresRepository;
import pe.edu.unasam.app.service.ComprasService;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final EstadoPorStock estadoPorStock;

    // Los precios de compra YA incluyen el IGV (como en las ventas): el total
    // es la suma de las líneas y el IGV se separa de él (total / 1.18)
    private static final BigDecimal FACTOR_IGV = new BigDecimal("1.18");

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

        BigDecimal total = BigDecimal.ZERO;
        List<DetalleCompras> detalles = new ArrayList<>();

        // 3. Procesar cada detalle. Los productos se bloquean antes para que una
        //    venta o compra simultánea no pise el stock que se suma aquí.
        productosRepository.bloquearParaActualizar(
                dto.getDetalles().stream().map(DetalleCompraRequestDTO::getIdProducto).distinct().toList());
        List<Integer> stockTrasCadaLinea = new ArrayList<>();
        for (DetalleCompraRequestDTO d : dto.getDetalles()) {
            Productos producto = productosRepository.findById(d.getIdProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption(
                            "Producto no encontrado: " + d.getIdProducto()));

            // El precio se redondea a 2 decimales ANTES de calcular el total
            // (en la base se guarda con 2): así precio x cantidad = total
            BigDecimal precioUnitario = d.getPrecioUnitario().setScale(2, RoundingMode.HALF_UP);
            if (precioUnitario.signum() <= 0)
                throw new ReglaDeNegocioExeption("El precio de compra debe ser al menos 0.01.");
            BigDecimal totalLinea = precioUnitario
                    .multiply(BigDecimal.valueOf(d.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleCompras detalle = DetalleCompras.builder()
                    .compra(compra)
                    .producto(producto)
                    .cantidad(d.getCantidad())
                    .precioUnitario(precioUnitario)
                    .total(totalLinea)
                    .build();

            detalles.add(detalle);
            total = total.add(totalLinea);

            producto.incrementarStock(d.getCantidad());
            producto.setPrecioCompra(precioUnitario);
            estadoPorStock.actualizar(producto); // si estaba "Agotado" vuelve a "Disponible"
            productosRepository.save(producto);
            stockTrasCadaLinea.add(producto.getStockActual());
        }

        // Igual que en ventas: subtotal = total / 1.18, IGV = total - subtotal
        BigDecimal subTotal = total.divide(FACTOR_IGV, 2, RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subTotal);

        compra.setSubTotal(subTotal);
        compra.setIgv(igv);
        compra.setTotal(total);
        compra.setDetalles(detalles);

        Compras guardada = comprasRepository.save(compra);

        // Kardex: una entrada por cada producto comprado
        for (int i = 0; i < guardada.getDetalles().size(); i++) {
            DetalleCompras d = guardada.getDetalles().get(i);
            kardexService.registrar(d.getProducto(), MovimientoInventario.COMPRA, d.getCantidad(),
                    stockTrasCadaLinea.get(i), "Compra #" + guardada.getIdcompra(), null, null, guardada.getIdcompra());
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
        return comprasRepository.listarConDetalle().stream().map(this::toResponse).toList();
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
package pe.edu.unasam.app.service.impl;

import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;

import pe.edu.unasam.app.dto.request.DetalleVentaRequestDTO;
import pe.edu.unasam.app.dto.request.VentaRequestDTO;
import pe.edu.unasam.app.dto.response.VentaResponseDTO;
import pe.edu.unasam.app.entity.*;
import pe.edu.unasam.app.repository.*;
import pe.edu.unasam.app.service.VentasService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VentasServiceImpl implements VentasService {

    private final VentasRepository ventasRepository;
    private final ProductosRepository productoRepository;
    private final TurnoCajaRepository turnoCajaRepository;
    private final ClientesRepository clientesRepository;
    private final TipoComprobanteRepository tipoComprobanteRepository;
    private final MetodoPagoRepository metodoPagoRepository;

    @Override
    @Transactional // ¡CRUCIAL! Si algo falla (ej. stock negativo), se revierte todo.
    public VentaResponseDTO crearVenta(VentaRequestDTO request) {

        // 1. Validar que la caja esté ABIERTA
        TurnoCaja turno = turnoCajaRepository.findById(request.getIdTurnoCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado"));
        if (turno.getCierre() != null) {
            throw new ReglaDeNegocioExeption("No se puede realizar la venta. El turno de caja está CERRADO.");
        }

        // 2. Buscar Entidades
        Clientes cliente = clientesRepository.findById(request.getIdCliente())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cliente no encontrado"));
        TipoComprobante comprobante = tipoComprobanteRepository.findById(request.getIdTipoComprobante())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Tipo de comprobante no encontrado"));
        MetodoPago metodoPago = metodoPagoRepository.findById(request.getIdMetodoPago())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Método de pago no encontrado"));

        Ventas nuevaVenta = new Ventas();
        nuevaVenta.setTurnoCaja(turno);
        nuevaVenta.setCliente(cliente);
        nuevaVenta.setTipoComprobante(comprobante);
        nuevaVenta.setMetodoPago(metodoPago);
        nuevaVenta.setMontoRecibido(request.getMontoRecibido());

        BigDecimal totalVenta = BigDecimal.ZERO;

        // 3. Procesar Detalles y Actualizar Inventario (Stock)
        for (DetalleVentaRequestDTO detReq : request.getDetalles()) {
            Productos producto = productoRepository.findById(detReq.getIdProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Producto " + detReq.getIdProducto() + " no encontrado"));

            // Validamos únicamente si el stock alcanza según tu constraint SQL (chk_stock_positivo)
            if (producto.getStockActual() < detReq.getCantidad()) {
                throw new ReglaDeNegocioExeption("Stock insuficiente para: " + producto.getNombreProducto() + ". Stock actual: " + producto.getStockActual());
            }

            // Restamos el stock (Reemplaza al Trigger de la BD)
            producto.setStockActual(producto.getStockActual() - detReq.getCantidad());
            productoRepository.save(producto);

            // Creamos el detalle usando el precio VIGENTE del producto
            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(producto);
            detalle.setCantidad(detReq.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecioVenta()); // ¡Seguridad! Se toma de la BD, no del Frontend.

            // Calculamos el subtotal del detalle para la suma global
            BigDecimal totalDetalle = producto.getPrecioVenta().multiply(new BigDecimal(detReq.getCantidad()));

            // 🟢 SOLUCIÓN AÑADIDA AQUÍ: Pasamos el total calculado al detalle para que MySQL no se queje
            detalle.setTotal(totalDetalle);

            totalVenta = totalVenta.add(totalDetalle);

            nuevaVenta.addDetalle(detalle);
        }

        // 4. Matemáticas de Servidor
        // Subtotal = Total / 1.18
        BigDecimal subTotal = totalVenta.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
        // IGV = Total - Subtotal (Garantiza que la suma cuadre exacto al centavo)
        BigDecimal igv = totalVenta.subtract(subTotal);

        if (request.getMontoRecibido().compareTo(totalVenta) < 0) {
            throw new ReglaDeNegocioExeption("El monto recibido (" + request.getMontoRecibido() + ") es menor al total a pagar (" + totalVenta + ")");
        }

        BigDecimal vuelto = request.getMontoRecibido().subtract(totalVenta);

        nuevaVenta.setSubTotal(subTotal);
        nuevaVenta.setIgv(igv);
        nuevaVenta.setTotal(totalVenta);
        nuevaVenta.setVuelto(vuelto);

        // 5. Guardar (Se guardan Ventas y Detalles al mismo tiempo por CascadeType.ALL)
        Ventas ventaGuardada = ventasRepository.save(nuevaVenta);

        // 6. Retornar mapeado
        return mapearAResponse(ventaGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponseDTO obtenerVenta(Long id) {
        Ventas venta = ventasRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Venta no encontrada"));
        return mapearAResponse(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarVentas() {
        return ventasRepository.findAll().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    private VentaResponseDTO mapearAResponse(Ventas venta) {
        List<VentaResponseDTO.DetalleResponse> detallesDto = venta.getDetalles().stream()
                .map(d -> VentaResponseDTO.DetalleResponse.builder()
                        .idproducto(String.valueOf(d.getProducto().getIdproducto()))
                        .nombreProducto(d.getProducto().getNombreProducto())
                        .cantidad(d.getCantidad())
                        .precioUnitario(d.getPrecioUnitario())
                        .total(d.getTotal()) // 🟢 Ahora lee el total directamente del detalle guardado
                        .build())
                .collect(Collectors.toList());

        return VentaResponseDTO.builder()
                .idVenta(venta.getIdVenta())
                .fecha(venta.getFecha())
                .subTotal(venta.getSubTotal())
                .igv(venta.getIgv())
                .total(venta.getTotal())
                .montoRecibido(venta.getMontoRecibido())
                .vuelto(venta.getVuelto())
                .cliente(venta.getCliente().getIdtercero().toString()) // Ajustar según tu Entity de Cliente
                .comprobante(venta.getTipoComprobante().getTipoComprobante())
                .metodoPago(venta.getMetodoPago().getMetodoPago())
                .detalles(detallesDto)
                .build();
    }
}
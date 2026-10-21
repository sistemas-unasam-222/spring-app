package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.dto.request.DetalleVentaRequestDTO;
import pe.edu.unasam.app.dto.request.VentaRequestDTO;
import pe.edu.unasam.app.dto.response.VentaResponseDTO;
import pe.edu.unasam.app.entity.*;
import pe.edu.unasam.app.exeption.RecursoDuplicadoExeption;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.*;
import pe.edu.unasam.app.service.VentasService;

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
    private final SeriesRepository seriesRepository;
    private final MetodoPagoRepository metodoPagoRepository;

    @Override
    @Transactional
    public VentaResponseDTO crearVenta(VentaRequestDTO request) {

        // 1. Validar que el Turno de Caja exista y esté ABIERTO
        TurnoCaja turno = turnoCajaRepository.findById(request.getIdTurnoCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado con ID: " + request.getIdTurnoCaja()));
        if (turno.getCierre() != null) {
            throw new ReglaDeNegocioExeption("No se puede realizar la venta. El turno de caja está CERRADO.");
        }

        // 2. Buscar Serie, Cliente y Método de Pago
        Series serie = seriesRepository.findById(request.getIdSerie())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Serie no encontrada con ID: " + request.getIdSerie()));

        Clientes cliente = clientesRepository.findById(request.getIdCliente())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cliente no encontrado con ID: " + request.getIdCliente()));

        MetodoPago metodoPago = metodoPagoRepository.findById(request.getIdMetodoPago())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Método de pago no encontrado con ID: " + request.getIdMetodoPago()));

        // 3. Determinar y formatear el número correlativo (VARCHAR 8)
        String numeroComprobante = resolverNumeroComprobante(serie.getIdSerie(), request.getNumero());

        if (ventasRepository.existsBySerie_IdSerieAndNumero(serie.getIdSerie(), numeroComprobante)) {
            throw new RecursoDuplicadoExeption("El comprobante " + serie.getSerie() + "-" + numeroComprobante + " ya se encuentra registrado.");
        }

        // 4. Instanciar cabecera de Venta
        Ventas nuevaVenta = new Ventas();
        nuevaVenta.setSerie(serie);
        nuevaVenta.setNumero(numeroComprobante);
        nuevaVenta.setTurnoCaja(turno);
        nuevaVenta.setCliente(cliente);
        nuevaVenta.setMetodoPago(metodoPago);
        nuevaVenta.setMontoRecibido(request.getMontoRecibido().setScale(2, RoundingMode.HALF_UP));

        BigDecimal totalVenta = BigDecimal.ZERO;

        // 5. Procesar cada detalle y descontar stock
        for (DetalleVentaRequestDTO detReq : request.getDetalles()) {
            Productos producto = productoRepository.findById(detReq.getIdProducto())
                    .orElseThrow(() -> new RecursoNoEncontradoExeption("Producto no encontrado: " + detReq.getIdProducto()));

            if (producto.getStockActual() < detReq.getCantidad()) {
                throw new ReglaDeNegocioExeption("Stock insuficiente para '" + producto.getNombreProducto()
                        + "'. Stock disponible: " + producto.getStockActual());
            }

            // Descontar stock
            producto.setStockActual(producto.getStockActual() - detReq.getCantidad());
            productoRepository.save(producto);

            // Calcular total de línea con el precio oficial de la BD
            BigDecimal precioUnitario = producto.getPrecioVenta().setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalLinea = precioUnitario.multiply(BigDecimal.valueOf(detReq.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleVenta detalle = DetalleVenta.builder()
                    .producto(producto)
                    .cantidad(detReq.getCantidad())
                    .precioUnitario(precioUnitario)
                    .total(totalLinea)
                    .build();

            totalVenta = totalVenta.add(totalLinea);
            nuevaVenta.addDetalle(detalle);
        }

        // 6. Cálculos financieros (IGV 18%)
        BigDecimal subTotal = totalVenta.divide(new BigDecimal("1.18"), 2, RoundingMode.HALF_UP);
        BigDecimal igv = totalVenta.subtract(subTotal).setScale(2, RoundingMode.HALF_UP);

        if (request.getMontoRecibido().compareTo(totalVenta) < 0) {
            throw new ReglaDeNegocioExeption("El monto recibido (" + request.getMontoRecibido()
                    + ") es menor al total a pagar (" + totalVenta + ").");
        }

        BigDecimal vuelto = request.getMontoRecibido().subtract(totalVenta).setScale(2, RoundingMode.HALF_UP);

        nuevaVenta.setSubTotal(subTotal);
        nuevaVenta.setIgv(igv);
        nuevaVenta.setTotal(totalVenta);
        nuevaVenta.setVuelto(vuelto);

        // 7. Guardar venta y detalles en cascada
        Ventas ventaGuardada = ventasRepository.save(nuevaVenta);

        return mapearAResponse(ventaGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponseDTO obtenerVenta(Long id) {
        Ventas venta = ventasRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Venta no encontrada con ID: " + id));
        return mapearAResponse(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarVentas() {
        return ventasRepository.findAllByOrderByIdVentaDesc().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // GENERADOR Y FORMATEADOR DE CORRELATIVO (8 CARACTERES)
    // ============================================================
    private String resolverNumeroComprobante(Integer idSerie, String numeroRequest) {
        if (numeroRequest == null || numeroRequest.isBlank()) {
            String ultimo = ventasRepository.obtenerUltimoNumeroPorSerie(idSerie).orElse("00000000");
            try {
                int siguiente = Integer.parseInt(ultimo.trim()) + 1;
                return String.format("%08d", siguiente);
            } catch (NumberFormatException e) {
                throw new ReglaDeNegocioExeption("El último número de esta serie (" + ultimo + ") no es numérico. Ingrese el número manualmente.");
            }
        }

        String limpio = numeroRequest.trim();
        if (limpio.matches("\\d+")) {
            // Si el usuario envía "1" o "25", lo formatea automáticamente a "00000001" o "00000025"
            return String.format("%08d", Integer.parseInt(limpio));
        }
        return limpio;
    }

    // ============================================================
    // MAPPER JERÁRQUICO Y ORDENADO
    // ============================================================
    private VentaResponseDTO mapearAResponse(Ventas venta) {
        Series serie = (Series) Hibernate.unproxy(venta.getSerie());
        TipoComprobante tipoComp = (TipoComprobante) Hibernate.unproxy(serie.getTipoComprobante());
        MetodoPago metodoPago = (MetodoPago) Hibernate.unproxy(venta.getMetodoPago());
        Clientes cliente = (Clientes) Hibernate.unproxy(venta.getCliente());
        Terceros tercero = (Terceros) Hibernate.unproxy(cliente.getTercero());

        String nombreCliente = tercero instanceof Empresas e ? e.getRazonSocial()
                : (tercero instanceof Personas p ? p.getApellidoPa() + " " + p.getApellidoMa() + ", " + p.getNombres() : "Cliente");

        String comprobanteFormateado = serie.getSerie() + "-" + venta.getNumero();

        VentaResponseDTO.ComprobanteDTO comprobanteDTO = VentaResponseDTO.ComprobanteDTO.builder()
                .idTipoComprobante(tipoComp.getIdTipoComprobante())
                .tipoComprobante(tipoComp.getTipoComprobante())
                .idSerie(serie.getIdSerie())
                .serie(serie.getSerie())
                .numero(venta.getNumero())
                .comprobanteFormateado(comprobanteFormateado)
                .build();

        VentaResponseDTO.ClienteDTO clienteDTO = VentaResponseDTO.ClienteDTO.builder()
                .idCliente(cliente.getIdtercero())
                .nombreCompleto(nombreCliente)
                .build();

        VentaResponseDTO.ResumenPagoDTO resumenPagoDTO = VentaResponseDTO.ResumenPagoDTO.builder()
                .idMetodoPago(metodoPago.getIdMetodoPago())
                .metodoPago(metodoPago.getMetodoPago())
                .subTotal(venta.getSubTotal())
                .igv(venta.getIgv())
                .total(venta.getTotal())
                .montoRecibido(venta.getMontoRecibido())
                .vuelto(venta.getVuelto())
                .build();

        List<VentaResponseDTO.DetalleResponse> detallesDTO = venta.getDetalles().stream()
                .map(d -> {
                    Productos prod = (Productos) Hibernate.unproxy(d.getProducto());
                    return VentaResponseDTO.DetalleResponse.builder()
                            .idDetalleVenta(d.getIdDetalleVenta())
                            .idProducto(prod.getIdproducto())
                            .nombreProducto(prod.getNombreProducto())
                            .cantidad(d.getCantidad())
                            .precioUnitario(d.getPrecioUnitario())
                            .total(d.getTotal())
                            .stockActualDespues(prod.getStockActual())
                            .build();
                })
                .collect(Collectors.toList());

        return VentaResponseDTO.builder()
                .idVenta(venta.getIdVenta())
                .fecha(venta.getFecha())
                .idTurnoCaja(venta.getTurnoCaja().getIdTurnoCaja())
                .comprobante(comprobanteDTO)
                .cliente(clienteDTO)
                .resumenPago(resumenPagoDTO)
                .detalles(detallesDTO)
                .build();
    }
}
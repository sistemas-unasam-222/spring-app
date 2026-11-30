package pe.edu.unasam.app.service.impl;

import java.util.Map;
import java.util.HashMap;
import java.time.OffsetDateTime;
import pe.edu.unasam.app.service.KardexService;
import pe.edu.unasam.app.config.UsuarioActual;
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
    private final UsuariosRespository usuariosRespository;
    private final KardexService kardexService;

    /**
     * Regla de negocio del cliente según el comprobante:
     * - Boleta simple: siempre a "Cliente varios" (sin DNI).
     * - Boleta: cliente identificado con su DNI (no "Cliente varios").
     * - Factura: cliente con RUC (nunca "Cliente varios").
     */
    static void validarClienteSegunComprobante(Series serie, Clientes cliente) {
        TipoComprobante tipo = (TipoComprobante) Hibernate.unproxy(serie.getTipoComprobante());
        // "BOLETA_SIMPLE", "Boleta simple"... -> "BOLETASIMPLE"
        String nombreTipo = tipo.getTipoComprobante().toUpperCase().replaceAll("[^A-Z]", "");
        Terceros tercero = (Terceros) Hibernate.unproxy(cliente.getTercero());
        boolean esClienteVarios = tercero instanceof Personas p
                && ClientesServiceImpl.DNI_CLIENTE_VARIOS.equals(p.getDni());

        if (nombreTipo.equals("BOLETASIMPLE")) {
            if (!esClienteVarios)
                throw new ReglaDeNegocioExeption("La boleta simple solo se emite a Cliente varios. "
                        + "Para poner los datos del cliente usa Boleta.");
        } else if (nombreTipo.equals("BOLETA")) {
            if (esClienteVarios || !(tercero instanceof Personas))
                throw new ReglaDeNegocioExeption("La boleta necesita un cliente con DNI. "
                        + "Para vender sin DNI usa Boleta simple.");
        } else if (nombreTipo.equals("FACTURA")) {
            if (esClienteVarios || !(tercero instanceof Empresas))
                throw new ReglaDeNegocioExeption("La factura necesita un cliente con RUC.");
        }
    }

    @Override
    @Transactional
    public VentaResponseDTO crearVenta(VentaRequestDTO request) {

        // 1. Validar que el Turno de Caja exista y esté ABIERTO
        TurnoCaja turno = turnoCajaRepository.findById(request.getIdTurnoCaja())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Turno de caja no encontrado con ID: " + request.getIdTurnoCaja()));
        if (turno.getCierre() != null) {
            throw new ReglaDeNegocioExeption("No se puede realizar la venta. El turno de caja está CERRADO.");
        }
        // Cada uno trabaja en su propio turno; el dueño puede en cualquiera
        if (!UsuarioActual.esDueno()
                && !java.util.Objects.equals(turno.getColaborador().getIdtercero(), UsuarioActual.id())) {
            throw new ReglaDeNegocioExeption("Solo puedes vender en tu propio turno de caja.");
        }

        // 2. Buscar Serie, Cliente y Método de Pago
        Series serie = seriesRepository.findById(request.getIdSerie())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Serie no encontrada con ID: " + request.getIdSerie()));

        Clientes cliente = clientesRepository.findById(request.getIdCliente())
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Cliente no encontrado con ID: " + request.getIdCliente()));

        validarClienteSegunComprobante(serie, cliente);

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
        nuevaVenta.setIdUsuario(UsuarioActual.id()); // quién vende

        BigDecimal totalVenta = BigDecimal.ZERO;

        // 5. Procesar cada detalle y descontar stock. Antes se bloquean los
        //    productos: otra venta simultánea del mismo producto espera, y al
        //    leerlo aquí el stock ya es el real (no se vende de más).
        productoRepository.bloquearParaActualizar(
                request.getDetalles().stream().map(DetalleVentaRequestDTO::getIdProducto).distinct().toList());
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

        // 8. Kardex: una salida por cada producto vendido
        String referencia = serie.getSerie() + "-" + numeroComprobante;
        for (DetalleVenta d : ventaGuardada.getDetalles()) {
            kardexService.registrar(d.getProducto(), MovimientoInventario.VENTA, -d.getCantidad(),
                    referencia, null, ventaGuardada.getIdVenta(), null);
        }

        // 9. Historial del cliente (n.º de compras: define NUEVO / FRECUENTE / VIP)
        cliente.setHistorial((cliente.getHistorial() == null ? 0 : cliente.getHistorial()) + 1);
        clientesRepository.save(cliente);

        return mapearAResponse(ventaGuardada);
    }

    @Override
    @Transactional
    public VentaResponseDTO anularVenta(Long id, String motivo) {
        // Primero se bloquea la venta: una segunda anulación simultánea espera
        // aquí y, al continuar, ya la encuentra ANULADA (no devuelve stock dos veces)
        ventasRepository.bloquearParaAnular(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Venta no encontrada con ID: " + id));
        Ventas venta = ventasRepository.buscarConDetalles(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Venta no encontrada con ID: " + id));

        if (Ventas.ANULADA.equals(venta.getEstado()))
            throw new ReglaDeNegocioExeption("Esta venta ya está anulada.");

        boolean turnoCerrado = venta.getTurnoCaja().getCierre() != null;
        if ("VENDEDOR".equals(UsuarioActual.rol())) {
            // El vendedor solo anula sus propias ventas, con su turno todavía abierto
            if (!java.util.Objects.equals(venta.getIdUsuario(), UsuarioActual.id()))
                throw new ReglaDeNegocioExeption("Solo puedes anular las ventas que registraste tú.");
            if (turnoCerrado)
                throw new ReglaDeNegocioExeption("El turno de esta venta ya se cerró: pide la anulación al dueño.");
        } else if (turnoCerrado && !UsuarioActual.esDueno()) {
            // Con el turno cerrado el arqueo ya se hizo: solo el dueño puede anular
            throw new ReglaDeNegocioExeption("El turno de caja de esta venta ya se cerró: solo el dueño puede anularla.");
        }

        String motivoLimpio = motivo.trim();
        String referencia = venta.getSerie().getSerie() + "-" + venta.getNumero();

        // Devolver el stock y dejarlo en el kardex (productos bloqueados, igual que al vender)
        productoRepository.bloquearParaActualizar(
                venta.getDetalles().stream().map(d -> d.getProducto().getIdproducto()).distinct().toList());
        for (DetalleVenta d : venta.getDetalles()) {
            Productos producto = d.getProducto();
            producto.setStockActual(producto.getStockActual() + d.getCantidad());
            productoRepository.save(producto);
            kardexService.registrar(producto, MovimientoInventario.ANULACION_VENTA, d.getCantidad(),
                    referencia, motivoLimpio, venta.getIdVenta(), null);
        }

        Clientes cliente = venta.getCliente();
        if (cliente.getHistorial() != null && cliente.getHistorial() > 0) {
            cliente.setHistorial(cliente.getHistorial() - 1);
            clientesRepository.save(cliente);
        }

        venta.setEstado(Ventas.ANULADA);
        venta.setFechaAnulacion(OffsetDateTime.now());
        venta.setMotivoAnulacion(motivoLimpio);
        venta.setIdUsuarioAnulacion(UsuarioActual.id());

        return mapearAResponse(ventasRepository.save(venta));
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponseDTO obtenerVenta(Long id) {
        Ventas venta = ventasRepository.buscarConDetalles(id)
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Venta no encontrada con ID: " + id));
        return mapearAResponse(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarVentas() {
        // Nombres de los vendedores en una sola consulta para todo el listado
        Map<Long, String> vendedores = nombresDeUsuarios();
        return ventasRepository.listarConDetalles().stream()
                .map(v -> mapearAResponse(v, vendedores))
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
        return mapearAResponse(venta, nombresDeUsuarios());
    }

    // idtercero del usuario -> "Nombres ApellidoPaterno" (tabla pequeña: una consulta)
    private Map<Long, String> nombresDeUsuarios() {
        Map<Long, String> nombres = new HashMap<>();
        for (Usuarios u : usuariosRespository.listarConRol()) {
            Terceros t = (Terceros) Hibernate.unproxy(u.getTercero());
            nombres.put(u.getIdtercero(), t instanceof Personas p
                    ? p.getNombres() + " " + p.getApellidoPa()
                    : u.getUsuario());
        }
        return nombres;
    }

    private VentaResponseDTO mapearAResponse(Ventas venta, Map<Long, String> vendedores) {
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
                .numeroDocumento(tercero instanceof Empresas e2 ? e2.getRuc()
                        : (tercero instanceof Personas p2 ? p2.getDni() : null))
                .direccion(tercero.getDireccion())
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
                .estado(venta.getEstado())
                .idUsuario(venta.getIdUsuario())
                .vendedor(venta.getIdUsuario() == null ? null : vendedores.get(venta.getIdUsuario()))
                .anulacion(Ventas.ANULADA.equals(venta.getEstado())
                        ? VentaResponseDTO.AnulacionDTO.builder()
                                .fecha(venta.getFechaAnulacion())
                                .motivo(venta.getMotivoAnulacion())
                                .usuario(venta.getIdUsuarioAnulacion() == null ? null
                                        : usuariosRespository.findById(venta.getIdUsuarioAnulacion())
                                                .map(Usuarios::getUsuario).orElse(null))
                                .build()
                        : null)
                .build();
    }
}
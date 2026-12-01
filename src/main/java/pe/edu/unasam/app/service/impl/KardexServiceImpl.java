package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.config.UsuarioActual;
import pe.edu.unasam.app.dto.request.AjusteInventarioRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoInventarioResponseDTO;
import pe.edu.unasam.app.entity.MovimientoInventario;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.entity.Usuarios;
import pe.edu.unasam.app.exeption.RecursoNoEncontradoExeption;
import pe.edu.unasam.app.exeption.ReglaDeNegocioExeption;
import pe.edu.unasam.app.repository.MovimientoInventarioRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.repository.UsuariosRespository;
import pe.edu.unasam.app.service.KardexService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KardexServiceImpl implements KardexService {

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductosRepository productosRepository;
    private final UsuariosRespository usuariosRespository;
    private final EstadoPorStock estadoPorStock;

    @Override
    @Transactional
    public void registrar(Productos producto, String tipo, int cantidad, String referencia,
                          String motivo, Long idVenta, Long idCompra) {
        registrar(producto, tipo, cantidad, producto.getStockActual(), referencia, motivo, idVenta, idCompra);
    }

    @Override
    @Transactional
    public void registrar(Productos producto, String tipo, int cantidad, int stockResultante, String referencia,
                          String motivo, Long idVenta, Long idCompra) {
        if (cantidad == 0) return;
        movimientoRepository.save(MovimientoInventario.builder()
                .producto(producto)
                .tipo(tipo)
                .cantidad(cantidad)
                .stockResultante(stockResultante)
                .referencia(referencia)
                .motivo(motivo)
                .idVenta(idVenta)
                .idCompra(idCompra)
                .idUsuario(UsuarioActual.id())
                .build());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoInventarioResponseDTO> kardexDeProducto(String idProducto) {
        if (!productosRepository.existsById(idProducto))
            throw new RecursoNoEncontradoExeption("Producto no encontrado: " + idProducto);

        List<MovimientoInventario> movimientos = movimientoRepository.kardexDeProducto(idProducto);

        // Nombres de usuario en una sola consulta
        List<Long> ids = movimientos.stream().map(MovimientoInventario::getIdUsuario)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, String> usuarios = usuariosRespository.findAllById(ids).stream()
                .collect(Collectors.toMap(Usuarios::getIdtercero, Usuarios::getUsuario));

        return movimientos.stream().map(m -> mapear(m, usuarios.get(m.getIdUsuario()))).toList();
    }

    @Override
    @Transactional
    public MovimientoInventarioResponseDTO ajustar(AjusteInventarioRequestDTO request) {
        // Bloqueado mientras se ajusta: una venta simultánea no pisa el nuevo stock
        Productos producto = productosRepository.bloquearParaActualizar(List.of(request.getIdProducto())).stream()
                .findFirst()
                .orElseThrow(() -> new RecursoNoEncontradoExeption("Producto no encontrado: " + request.getIdProducto()));

        int cantidad = request.getCantidad();
        if (cantidad == 0) throw new ReglaDeNegocioExeption("La cantidad del ajuste no puede ser 0.");
        // La merma siempre resta, aunque se escriba en positivo
        if (MovimientoInventario.MERMA.equals(request.getTipo())) cantidad = -Math.abs(cantidad);

        int nuevoStock = producto.getStockActual() + cantidad;
        if (nuevoStock < 0)
            throw new ReglaDeNegocioExeption("El stock de '" + producto.getNombreProducto() + "' quedaría en "
                    + nuevoStock + ". Stock actual: " + producto.getStockActual() + ".");

        producto.setStockActual(nuevoStock);
        estadoPorStock.actualizar(producto); // "Agotado" / "Disponible" según el nuevo stock
        productosRepository.save(producto);

        MovimientoInventario movimiento = movimientoRepository.save(MovimientoInventario.builder()
                .producto(producto)
                .tipo(request.getTipo())
                .cantidad(cantidad)
                .stockResultante(nuevoStock)
                .motivo(request.getMotivo().trim())
                .idUsuario(UsuarioActual.id())
                .build());

        String usuario = movimiento.getIdUsuario() == null ? null
                : usuariosRespository.findById(movimiento.getIdUsuario()).map(Usuarios::getUsuario).orElse(null);
        return mapear(movimiento, usuario);
    }

    private MovimientoInventarioResponseDTO mapear(MovimientoInventario m, String usuario) {
        return MovimientoInventarioResponseDTO.builder()
                .idMovimiento(m.getIdMovimientoInventario())
                .fecha(m.getFecha())
                .idProducto(m.getProducto().getIdproducto())
                .nombreProducto(m.getProducto().getNombreProducto())
                .tipo(m.getTipo())
                .cantidad(m.getCantidad())
                .stockResultante(m.getStockResultante())
                .referencia(m.getReferencia())
                .motivo(m.getMotivo())
                .usuario(usuario)
                .build();
    }
}

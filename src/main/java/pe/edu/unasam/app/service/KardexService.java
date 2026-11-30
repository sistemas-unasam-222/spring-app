package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.AjusteInventarioRequestDTO;
import pe.edu.unasam.app.dto.response.MovimientoInventarioResponseDTO;
import pe.edu.unasam.app.entity.Productos;

import java.util.List;

public interface KardexService {

    /**
     * Registra un movimiento DESPUÉS de haber cambiado el stock del producto
     * (el stock resultante se toma del producto). Lo usan ventas, compras,
     * anulaciones y el alta de productos.
     */
    void registrar(Productos producto, String tipo, int cantidad, String referencia,
                   String motivo, Long idVenta, Long idCompra);

    /**
     * Igual, pero con el stock resultante calculado por quien llama: hace falta
     * cuando un mismo producto se repite en una venta o compra (cada línea
     * deja un stock distinto, no el stock final del producto).
     */
    void registrar(Productos producto, String tipo, int cantidad, int stockResultante, String referencia,
                   String motivo, Long idVenta, Long idCompra);

    List<MovimientoInventarioResponseDTO> kardexDeProducto(String idProducto);

    // Ajuste manual o merma: cambia el stock y lo deja en el kardex
    MovimientoInventarioResponseDTO ajustar(AjusteInventarioRequestDTO request);
}

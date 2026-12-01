package pe.edu.unasam.app.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import pe.edu.unasam.app.dto.request.ComprasRequestDTO;
import pe.edu.unasam.app.dto.request.DetalleCompraRequestDTO;
import pe.edu.unasam.app.dto.response.ComprasResponseDTO;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Productos;
import pe.edu.unasam.app.entity.Proveedores;
import pe.edu.unasam.app.repository.ComprasRepository;
import pe.edu.unasam.app.repository.ProductosRepository;
import pe.edu.unasam.app.repository.ProveedoresRepository;
import pe.edu.unasam.app.service.KardexService;

/**
 * Compras: el precio de compra YA incluye el IGV (como en ventas). 3 x 60.00 =
 * 180.00 de total; de ahí salen la base (152.54) y el IGV (27.46).
 * Prueba unitaria, sin base de datos.
 */
class CompraIgvIncluidoTest {

    @Test
    void elTotalEsLaSumaDeLasLineasYElIgvSeSeparaDeEl() {
        ComprasRepository compras = mock(ComprasRepository.class);
        ProductosRepository productos = mock(ProductosRepository.class);
        ProveedoresRepository proveedores = mock(ProveedoresRepository.class);
        ComprasServiceImpl servicio = new ComprasServiceImpl(compras, productos, proveedores, mock(KardexService.class),
                mock(EstadoPorStock.class));

        Proveedores proveedor = Proveedores.builder().idtercero(1L)
                .tercero(Empresas.builder().razonSocial("Proveedor").build()).build();
        Productos jbl = Productos.builder().idproducto("P0013").nombreProducto("PARLANTE JBL CLIP5")
                .stockActual(25).build();
        when(proveedores.findById(1L)).thenReturn(Optional.of(proveedor));
        when(productos.findById("P0013")).thenReturn(Optional.of(jbl));
        when(compras.save(any())).thenAnswer(i -> i.getArgument(0));

        ComprasResponseDTO compra = servicio.registrar(ComprasRequestDTO.builder()
                .fecha(LocalDate.of(2026, 11, 30)).idProveedor(1L)
                .detalles(List.of(DetalleCompraRequestDTO.builder()
                        .idProducto("P0013").cantidad(3).precioUnitario(new BigDecimal("60.00")).build()))
                .build());

        assertEquals(new BigDecimal("180.00"), compra.getTotal());
        assertEquals(new BigDecimal("152.54"), compra.getSubTotal());
        assertEquals(new BigDecimal("27.46"), compra.getIgv());
        assertEquals(28, jbl.getStockActual()); // y el stock sube igual que antes
    }
}

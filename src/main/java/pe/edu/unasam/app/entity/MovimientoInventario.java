package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Kardex: cada entrada (+) o salida (-) de stock de un producto.
 * Tipos: INICIAL, VENTA, COMPRA, ANULACION_VENTA, AJUSTE, MERMA.
 */
@Entity
@Table(name = "movimiento_inventario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovimientoInventario {

    public static final String INICIAL = "INICIAL";
    public static final String VENTA = "VENTA";
    public static final String COMPRA = "COMPRA";
    public static final String ANULACION_VENTA = "ANULACION_VENTA";
    public static final String AJUSTE = "AJUSTE";
    public static final String MERMA = "MERMA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmovimiento_inventario")
    @EqualsAndHashCode.Include
    private Long idMovimientoInventario;

    @Column(name = "fecha", nullable = false, updatable = false)
    private OffsetDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idproducto", nullable = false)
    private Productos producto;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    // Positivo = entrada, negativo = salida
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Stock del producto justo después del movimiento (null en el historial previo)
    @Column(name = "stock_resultante")
    private Integer stockResultante;

    // Comprobante o compra de origen (ej: "B001-00000018", "Compra #5")
    @Column(name = "referencia", length = 40)
    private String referencia;

    @Column(name = "motivo", length = 255)
    private String motivo;

    @Column(name = "fk_idventa")
    private Long idVenta;

    @Column(name = "fk_idcompra")
    private Long idCompra;

    // Usuario que hizo el movimiento (idtercero de usuarios)
    @Column(name = "fk_idusuario")
    private Long idUsuario;

    @PrePersist
    protected void onCreate() {
        if (fecha == null) fecha = OffsetDateTime.now();
    }
}

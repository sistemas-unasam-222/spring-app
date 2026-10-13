package pe.edu.unasam.app.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)

public class Productos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idproducto")
    @EqualsAndHashCode.Include
    private Long idproducto;

    @Column(name = "nombre_producto", nullable = false, length = 100)
    private String nombreProducto;

    @Column(name = "precio_compra", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioCompra;

    @Column(name = "precio_venta", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioVenta;


    // 🔑 NUEVO: inventario real
    @Column(name = "stock_actual", nullable = false)
    @Builder.Default
    private Integer stockActual = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_categoria_producto", nullable = false)
    private CategoriaProductos categoriaProducto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_idestado_producto", nullable = false)
    private EstadoProducto estadoProducto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fk_idcalidad_producto", nullable = false)
    private CalidadProducto calidadProducto;

    // ---- Métodos de negocio ----

    /** ¿El stock está por debajo o igual al mínimo? */
    public boolean necesitaReposicion() {
        return stockActual != null && stockMinimo != null && stockActual <= stockMinimo;
    }

    /** Suma stock (al comprar). */
    public void incrementarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
        this.stockActual = (this.stockActual == null ? 0 : this.stockActual) + cantidad;
    }

    /** Resta stock (al vender). */
    public void decrementarStock(int cantidad) {
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser positiva");
        if (this.stockActual == null || this.stockActual < cantidad)
            throw new IllegalStateException("Stock insuficiente");
        this.stockActual -= cantidad;
    }
}


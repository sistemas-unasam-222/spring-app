-- =====================================================================
-- Anulación de ventas e historial de inventario (kardex).
-- Ejecutar UNA sola vez, ANTES de levantar el backend con estos cambios
-- (las entidades ya usan estas columnas y la tabla nueva).
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Ventas: estado (EMITIDA / ANULADA), datos de la anulación y quién
--    registró la venta. Las ventas no se borran nunca: se anulan, para
--    que el correlativo de la serie (B001-00000018) quede registrado.
--    Si se elimina un usuario, sus ventas quedan sin usuario (SET NULL).
-- ---------------------------------------------------------------------
ALTER TABLE ventas
    ADD COLUMN estado VARCHAR(10) NOT NULL DEFAULT 'EMITIDA',
    ADD COLUMN fecha_anulacion DATETIME NULL,
    ADD COLUMN motivo_anulacion VARCHAR(255) NULL,
    ADD COLUMN fk_idusuario BIGINT NULL,
    ADD COLUMN fk_idusuario_anulacion BIGINT NULL,
    ADD CONSTRAINT chk_ventas_estado CHECK (estado IN ('EMITIDA', 'ANULADA')),
    ADD CONSTRAINT fk_ventas_usuario FOREIGN KEY (fk_idusuario)
        REFERENCES usuarios(idtercero) ON DELETE SET NULL,
    ADD CONSTRAINT fk_ventas_usuario_anulacion FOREIGN KEY (fk_idusuario_anulacion)
        REFERENCES usuarios(idtercero) ON DELETE SET NULL;

-- ---------------------------------------------------------------------
-- 2. Kardex: cada entrada (+) o salida (-) de stock con su motivo.
--    stock_resultante = stock del producto justo después del movimiento
--    (NULL en los movimientos históricos cargados en el bloque 3).
-- ---------------------------------------------------------------------
CREATE TABLE movimiento_inventario (
    idmovimiento_inventario BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fk_idproducto VARCHAR(8) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    stock_resultante INT NULL,
    referencia VARCHAR(40) NULL,
    motivo VARCHAR(255) NULL,
    fk_idventa BIGINT NULL,
    fk_idcompra BIGINT NULL,
    fk_idusuario BIGINT NULL,
    CONSTRAINT fk_movinv_producto FOREIGN KEY (fk_idproducto) REFERENCES productos(idproducto),
    CONSTRAINT fk_movinv_venta FOREIGN KEY (fk_idventa) REFERENCES ventas(idventa) ON DELETE SET NULL,
    CONSTRAINT fk_movinv_compra FOREIGN KEY (fk_idcompra) REFERENCES compras(idcompra) ON DELETE SET NULL,
    CONSTRAINT fk_movinv_usuario FOREIGN KEY (fk_idusuario) REFERENCES usuarios(idtercero) ON DELETE SET NULL,
    CONSTRAINT chk_movinv_tipo CHECK (tipo IN ('INICIAL', 'VENTA', 'COMPRA', 'ANULACION_VENTA', 'AJUSTE', 'MERMA')),
    CONSTRAINT chk_movinv_cantidad CHECK (cantidad <> 0)
) ENGINE=InnoDB;

-- El kardex se consulta por producto y en orden de fecha
CREATE INDEX idx_movinv_producto_fecha ON movimiento_inventario(fk_idproducto, fecha);

-- ---------------------------------------------------------------------
-- 3. Historial previo: se cargan las ventas y compras ya registradas
--    para que el kardex no empiece vacío.
-- ---------------------------------------------------------------------
INSERT INTO movimiento_inventario (fecha, fk_idproducto, tipo, cantidad, referencia, fk_idventa)
SELECT v.fecha, d.fk_idproducto, 'VENTA', -d.cantidad, CONCAT(s.serie, '-', v.numero), v.idventa
FROM detalle_venta d
JOIN ventas v ON v.idventa = d.fk_idventa
JOIN series s ON s.idserie = v.fk_idserie;

INSERT INTO movimiento_inventario (fecha, fk_idproducto, tipo, cantidad, referencia, fk_idcompra)
SELECT c.fecha, d.fk_idproducto, 'COMPRA', d.cantidad, CONCAT('Compra #', c.idcompra), c.idcompra
FROM detalle_compras d
JOIN compras c ON c.idcompra = d.fk_idcompra;

-- ---------------------------------------------------------------------
-- Verificación
-- ---------------------------------------------------------------------
-- SELECT estado, COUNT(*) FROM ventas GROUP BY estado;              -- todo EMITIDA
-- SELECT tipo, COUNT(*), SUM(cantidad) FROM movimiento_inventario GROUP BY tipo;

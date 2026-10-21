-- =====================================================================
-- Optimización de app_db (Railway) para el flujo de ventas actual.
-- Ejecutar UNA sola vez, en orden. Cada bloque es independiente.
-- Verificado el 2026-10-21: no hay datos que violen los CHECK nuevos y
-- no hay turnos de caja abiertos (requisito del bloque 4).
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Correo, dirección y celular OPCIONALES (registro rápido de clientes
--    desde Ventas). En MySQL varios NULL no chocan con UNIQUE.
--    Los celulares inventados para cumplir el NOT NULL pasan a NULL
--    (en el front se muestran como "Sin celular").
-- ---------------------------------------------------------------------
ALTER TABLE terceros
    MODIFY correo VARCHAR(120) NULL,
    MODIFY direccion VARCHAR(200) NULL,
    MODIFY celular VARCHAR(9) NULL;

UPDATE terceros SET celular = NULL WHERE celular IN ('999999999', '000000000');

-- ---------------------------------------------------------------------
-- 2. Índices duplicados: cada UNIQUE ya crea su propio índice, así que
--    estos solo ocupan espacio y hacen más lento cada INSERT/UPDATE.
-- ---------------------------------------------------------------------
DROP INDEX idx_personas_dni        ON personas;            -- duplica UNIQUE(dni)
DROP INDEX idx_empresas_ruc        ON empresas;            -- duplica UNIQUE(ruc)
DROP INDEX idx_usuarios_user       ON usuarios;            -- duplica UNIQUE(usuario)
DROP INDEX idx_ventas_serie_numero ON ventas;              -- duplica uq_ventas_serie_numero
DROP INDEX idcategoria_producto    ON categoria_producto;  -- PRIMARY KEY ya es único

-- ---------------------------------------------------------------------
-- 3. Índice que faltaba: GET /api/compras/rango filtra por fecha.
-- ---------------------------------------------------------------------
CREATE INDEX idx_compras_fecha ON compras(fecha);

-- ---------------------------------------------------------------------
-- 4. Una caja no puede tener dos turnos abiertos a la vez. MySQL no tiene
--    índices parciales: la columna virtual vale el id de la caja solo
--    mientras el turno está abierto (cierre NULL) y es UNIQUE. También
--    sirve de índice para buscar rápido "el turno abierto".
--    (No hace falta mapearla en JPA: es calculada.)
-- ---------------------------------------------------------------------
ALTER TABLE turno_caja
    ADD COLUMN caja_abierta VARCHAR(6)
        GENERATED ALWAYS AS (IF(cierre IS NULL, fk_idcaja, NULL)) VIRTUAL,
    ADD UNIQUE INDEX uq_turno_caja_abierta (caja_abierta);

-- ---------------------------------------------------------------------
-- 4b. Justificación del arqueo: obligatoria (en el backend) cuando lo
--     contado no coincide con lo esperado en caja.
-- ---------------------------------------------------------------------
ALTER TABLE turno_caja
    ADD COLUMN justificacion VARCHAR(255) NULL AFTER diferencia_arqueo;

-- ---------------------------------------------------------------------
-- 5. Reglas de inventario en la base (última línea de defensa si dos
--    ventas simultáneas descuentan el mismo stock).
-- ---------------------------------------------------------------------
ALTER TABLE productos
    ADD CONSTRAINT chk_productos_stock_positivo CHECK (stock_actual >= 0),
    ADD CONSTRAINT chk_productos_stock_minimo   CHECK (stock_minimo >= 0),
    ADD CONSTRAINT chk_productos_precios        CHECK (precio_compra >= 0 AND precio_venta >= 0);

-- ---------------------------------------------------------------------
-- 6. clientes.historial (n.º de compras, define NUEVO/FRECUENTE/VIP) está
--    desfasado en 9 clientes: se recalcula desde las ventas reales.
--    El backend debe sumar +1 en cada venta para que no vuelva a pasar.
-- ---------------------------------------------------------------------
UPDATE clientes c
SET historial = (SELECT COUNT(*) FROM ventas v WHERE v.fk_idcliente = c.idtercero);

-- ---------------------------------------------------------------------
-- Verificación
-- ---------------------------------------------------------------------
-- SELECT COLUMN_NAME, IS_NULLABLE FROM INFORMATION_SCHEMA.COLUMNS
-- WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'terceros'
--   AND COLUMN_NAME IN ('correo', 'direccion', 'celular'); -- YES, YES, YES
-- SHOW INDEX FROM personas;                                 -- sin idx_personas_dni
-- SHOW INDEX FROM turno_caja;                               -- con uq_turno_caja_abierta

-- =====================================================================
-- Foto de cada producto (tienda en línea y consulta de productos).
-- La imagen se guarda en Cloudinary; aquí solo queda su enlace (https).
-- NULL = sin foto: la tienda muestra el ícono de la categoría.
-- Ejecutar UNA sola vez. No modifica ningún dato existente.
-- =====================================================================

ALTER TABLE productos
    ADD COLUMN imagen_url VARCHAR(255) NULL AFTER nombre_producto;

-- Verificación
-- SELECT idproducto, nombre_producto, imagen_url FROM productos LIMIT 5;

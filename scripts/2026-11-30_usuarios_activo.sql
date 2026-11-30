-- =====================================================================
-- Deshabilitar usuarios (por ejemplo, alguien que ya no trabaja aquí).
-- No se borra nada: el usuario queda con activo = 0, no puede iniciar
-- sesión y su historial (ventas, caja, kardex) se conserva.
-- Todos los usuarios actuales quedan habilitados (DEFAULT 1).
-- Ejecutar UNA sola vez, ANTES de levantar el backend con este cambio.
-- =====================================================================

ALTER TABLE usuarios
    ADD COLUMN activo TINYINT(1) NOT NULL DEFAULT 1;

-- Verificación
-- SELECT idtercero, usuario, activo FROM usuarios;

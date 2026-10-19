-- =====================================================================
-- Correo y dirección pasan a ser OPCIONALES en `terceros`.
-- Motivo: al vender, el cliente se registra solo con su DNI/RUC (los
-- nombres llegan de RENIEC/SUNAT) y su celular; correo y dirección
-- pueden quedar vacíos (NULL).
--
-- ANTES: revisar el tipo actual con  SHOW CREATE TABLE terceros;  y, si
-- correo o direccion no son VARCHAR(120) / VARCHAR(200), usar su tipo real.
--
-- Ejecutar UNA sola vez en la base de datos (app_db en Aiven), antes de
-- levantar el backend con los cambios de la rama nagiBack.
-- MODIFY conserva los índices existentes (por ejemplo, un UNIQUE en
-- correo): en MySQL varios NULL no chocan con un índice UNIQUE.
-- =====================================================================

ALTER TABLE terceros
    MODIFY correo VARCHAR(120) NULL,
    MODIFY direccion VARCHAR(200) NULL;

-- Verificación (debe decir YES en IS_NULLABLE para ambas columnas):
-- SELECT COLUMN_NAME, IS_NULLABLE, COLUMN_TYPE
-- FROM INFORMATION_SCHEMA.COLUMNS
-- WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'terceros'
--   AND COLUMN_NAME IN ('correo', 'direccion');

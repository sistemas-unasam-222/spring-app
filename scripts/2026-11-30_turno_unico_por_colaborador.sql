-- =====================================================================
-- Una persona no puede tener dos turnos de caja abiertos a la vez.
-- El backend ya lo valida, pero dos aperturas simultáneas (doble clic, dos
-- pestañas) podían pasar las dos y dejar dos turnos abiertos, lo que rompía
-- GET /api/turnos-caja/mio. Igual que caja_abierta (script 2026-10-21): la
-- columna calculada vale el colaborador solo mientras el turno está abierto
-- (cierre NULL) y es UNIQUE; los turnos cerrados quedan en NULL y no cuentan.
-- (No hace falta mapearla en JPA: es calculada.)
-- Ejecutar UNA sola vez. Antes, verificar que nadie tenga dos turnos abiertos:
--   SELECT fk_idcolaborador, COUNT(*) FROM turno_caja
--   WHERE cierre IS NULL GROUP BY fk_idcolaborador HAVING COUNT(*) > 1;
-- =====================================================================

ALTER TABLE turno_caja
    ADD COLUMN colaborador_abierto BIGINT
        GENERATED ALWAYS AS (IF(cierre IS NULL, fk_idcolaborador, NULL)) VIRTUAL,
    ADD UNIQUE INDEX uq_turno_colaborador_abierto (colaborador_abierto);

-- Verificación
-- SHOW INDEX FROM turno_caja WHERE Key_name = 'uq_turno_colaborador_abierto';

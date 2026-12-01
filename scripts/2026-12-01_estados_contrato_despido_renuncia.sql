-- =====================================================================
-- Estados de contrato para cuando alguien deja de trabajar antes de tiempo.
-- "Activo" y "Finalizado" ahora los calcula el backend según las fechas;
-- "Despedido" y "Renunciado" se eligen a mano (y cierran el contrato hoy).
-- Ejecutar UNA sola vez. No modifica ningún contrato existente.
-- =====================================================================

INSERT INTO estado_contrato (estado_contrato)
SELECT 'Despedido' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM estado_contrato WHERE estado_contrato = 'Despedido');

INSERT INTO estado_contrato (estado_contrato)
SELECT 'Renunciado' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM estado_contrato WHERE estado_contrato = 'Renunciado');

-- Verificación
-- SELECT * FROM estado_contrato;

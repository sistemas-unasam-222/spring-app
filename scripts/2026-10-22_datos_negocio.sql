-- =====================================================================
-- Datos del negocio (encabezado de los tickets de venta).
-- Tabla de UNA sola fila (idnegocio = 1) que el dueño edita desde
-- Configuración > Datos del negocio. Ejecutar UNA sola vez.
-- =====================================================================

CREATE TABLE negocio (
    idnegocio INT PRIMARY KEY,
    razon_social VARCHAR(100) NOT NULL,
    nombre_comercial VARCHAR(100) NULL,
    ruc VARCHAR(11) NULL,
    direccion VARCHAR(200) NULL,
    telefono VARCHAR(20) NULL,
    mensaje_ticket VARCHAR(255) NULL,
    CONSTRAINT chk_negocio_una_fila CHECK (idnegocio = 1),
    CONSTRAINT chk_negocio_ruc CHECK (ruc IS NULL OR ruc REGEXP '^[0-9]{11}$')
) ENGINE=InnoDB;

-- Valores iniciales: el dueño los completa desde la pantalla
INSERT INTO negocio (idnegocio, razon_social, nombre_comercial, direccion, mensaje_ticket)
VALUES (1, 'Multiservicios Cristian', 'MS Cristian', 'Huaraz', '¡Gracias por su compra!');

-- Verificación
-- SELECT * FROM negocio;

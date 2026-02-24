-- ===================================================================
-- MIGRACIÓN DE TABLAS: VENTAS -> FACTURAS
-- Autor: Sistema de Facturas
-- Fecha: 21 de Julio 2025
-- Descripción: Migración de ventas/detalle_ventas a facturas/detalle_facturas
-- ===================================================================

-- 1. CREAR TABLA FACTURAS
CREATE TABLE facturas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_factura VARCHAR(50) UNIQUE NOT NULL,
    cliente_id BIGINT NOT NULL,
    vendedor_id BIGINT NOT NULL,
    fecha_factura TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) DEFAULT 0.00,
    descuento DECIMAL(10,2) DEFAULT 0.00,
    impuesto DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) DEFAULT 0.00,
    estado ENUM('PENDIENTE', 'COMPLETADA', 'CANCELADA', 'ANULADA') DEFAULT 'COMPLETADA',
    observaciones TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    -- Claves foráneas
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE RESTRICT,
    FOREIGN KEY (vendedor_id) REFERENCES empleados(id) ON DELETE RESTRICT,
    
    -- Índices para mejorar rendimiento
    INDEX idx_numero_factura (numero_factura),
    INDEX idx_cliente_id (cliente_id),
    INDEX idx_vendedor_id (vendedor_id),
    INDEX idx_fecha_factura (fecha_factura),
    INDEX idx_estado (estado)
);

-- 2. CREAR TABLA DETALLE_FACTURAS
CREATE TABLE detalle_facturas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    factura_id BIGINT NOT NULL,
    uniforme_id BIGINT NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario > 0),
    subtotal DECIMAL(10,2) NOT NULL,
    descuento_linea DECIMAL(10,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    
    -- Claves foráneas
    FOREIGN KEY (factura_id) REFERENCES facturas(id) ON DELETE CASCADE,
    FOREIGN KEY (uniforme_id) REFERENCES uniformes(id) ON DELETE RESTRICT,
    
    -- Índices para mejorar rendimiento
    INDEX idx_factura_id (factura_id),
    INDEX idx_uniforme_id (uniforme_id)
);

-- 3. MIGRAR DATOS DE VENTAS A FACTURAS (SI EXISTEN DATOS)
-- Esta sección se ejecutará solo si la tabla ventas existe y tiene datos
SET @table_exists = (SELECT COUNT(*)
    FROM information_schema.tables 
    WHERE table_schema = DATABASE() 
    AND table_name = 'ventas');

-- Migrar datos de ventas a facturas si la tabla existe
INSERT INTO facturas (
    numero_factura, cliente_id, vendedor_id, fecha_factura,
    subtotal, descuento, impuesto, total, estado,
    created_at, updated_at, created_by, updated_by
)
SELECT 
    COALESCE(numero_factura, CONCAT('FAC-', LPAD(id, 3, '0'))),
    cliente_id,
    vendedor_id,
    COALESCE(fecha_venta, NOW()),
    COALESCE(subtotal, 0.00),
    COALESCE(descuento, 0.00),
    COALESCE(impuesto, 0.00),
    COALESCE(total, 0.00),
    CASE 
        WHEN estado = 'PENDIENTE' THEN 'PENDIENTE'
        WHEN estado = 'COMPLETADA' THEN 'COMPLETADA'
        WHEN estado = 'CANCELADA' THEN 'CANCELADA'
        ELSE 'COMPLETADA'
    END,
    COALESCE(created_at, NOW()),
    COALESCE(updated_at, NOW()),
    created_by,
    updated_by
FROM ventas
WHERE @table_exists > 0;

-- 4. MIGRAR DATOS DE DETALLE_VENTAS A DETALLE_FACTURAS (SI EXISTEN DATOS)
SET @detalle_table_exists = (SELECT COUNT(*)
    FROM information_schema.tables 
    WHERE table_schema = DATABASE() 
    AND table_name = 'detalle_ventas');

-- Migrar detalles usando un JOIN para obtener el nuevo ID de factura
INSERT INTO detalle_facturas (
    factura_id, uniforme_id, cantidad, precio_unitario, subtotal,
    created_at, updated_at, created_by, updated_by
)
SELECT 
    f.id,
    dv.uniforme_id,
    dv.cantidad,
    dv.precio_unitario,
    dv.subtotal,
    COALESCE(dv.created_at, NOW()),
    COALESCE(dv.updated_at, NOW()),
    dv.created_by,
    dv.updated_by
FROM detalle_ventas dv
INNER JOIN ventas v ON dv.venta_id = v.id
INNER JOIN facturas f ON f.numero_factura = COALESCE(v.numero_factura, CONCAT('FAC-', LPAD(v.id, 3, '0')))
WHERE @detalle_table_exists > 0;

-- 5. INSERTAR DATOS DE EJEMPLO SI LAS TABLAS ESTÁN VACÍAS
-- Solo se ejecutará si no hay datos migrados

-- Verificar si necesitamos datos de ejemplo
SET @facturas_count = (SELECT COUNT(*) FROM facturas);

-- Insertar datos de ejemplo solo si no hay facturas
INSERT INTO facturas (numero_factura, cliente_id, vendedor_id, fecha_factura, subtotal, descuento, impuesto, total, estado, created_by)
SELECT 'FAC-001', 1, 1, NOW(), 100.00, 0.00, 19.00, 119.00, 'COMPLETADA', 'SYSTEM'
WHERE @facturas_count = 0 
AND EXISTS (SELECT 1 FROM clientes LIMIT 1)
AND EXISTS (SELECT 1 FROM empleados LIMIT 1);

INSERT INTO facturas (numero_factura, cliente_id, vendedor_id, fecha_factura, subtotal, descuento, impuesto, total, estado, created_by)
SELECT 'FAC-002', 1, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), 250.00, 25.00, 42.75, 267.75, 'COMPLETADA', 'SYSTEM'
WHERE @facturas_count = 0 
AND EXISTS (SELECT 1 FROM clientes LIMIT 1)
AND EXISTS (SELECT 1 FROM empleados LIMIT 1);

-- Insertar detalles de ejemplo
INSERT INTO detalle_facturas (factura_id, uniforme_id, cantidad, precio_unitario, subtotal, created_by)
SELECT f.id, 1, 2, 50.00, 100.00, 'SYSTEM'
FROM facturas f
WHERE f.numero_factura = 'FAC-001'
AND EXISTS (SELECT 1 FROM uniformes LIMIT 1)
AND @facturas_count = 0;

INSERT INTO detalle_facturas (factura_id, uniforme_id, cantidad, precio_unitario, subtotal, created_by)
SELECT f.id, 1, 5, 50.00, 250.00, 'SYSTEM'
FROM facturas f
WHERE f.numero_factura = 'FAC-002'
AND EXISTS (SELECT 1 FROM uniformes LIMIT 1)
AND @facturas_count = 0;

-- 6. CONFIGURAR AUTO-INCREMENT PARA FACTURAS
-- Asegurar que el próximo ID sea correcto
SET @max_id = (SELECT COALESCE(MAX(id), 0) FROM facturas);
SET @sql = CONCAT('ALTER TABLE facturas AUTO_INCREMENT = ', @max_id + 1);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 7. CONFIGURAR AUTO-INCREMENT PARA DETALLE_FACTURAS
SET @max_detalle_id = (SELECT COALESCE(MAX(id), 0) FROM detalle_facturas);
SET @sql = CONCAT('ALTER TABLE detalle_facturas AUTO_INCREMENT = ', @max_detalle_id + 1);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ===================================================================
-- VERIFICACIÓN DE LA MIGRACIÓN
-- ===================================================================

-- Mostrar resumen de la migración
SELECT 
    'FACTURAS' as tabla,
    COUNT(*) as total_registros,
    MIN(fecha_factura) as fecha_primera,
    MAX(fecha_factura) as fecha_ultima
FROM facturas

UNION ALL

SELECT 
    'DETALLE_FACTURAS' as tabla,
    COUNT(*) as total_registros,
    MIN(created_at) as fecha_primera,
    MAX(created_at) as fecha_ultima
FROM detalle_facturas;

-- Verificar integridad de datos
SELECT 
    f.numero_factura,
    f.total as total_factura,
    SUM(df.subtotal) as total_calculado,
    COUNT(df.id) as cantidad_detalles
FROM facturas f
LEFT JOIN detalle_facturas df ON f.id = df.factura_id
GROUP BY f.id, f.numero_factura, f.total
HAVING COUNT(df.id) > 0
ORDER BY f.numero_factura;

-- ===================================================================
-- COMENTARIOS PARA DESPUÉS DE LA MIGRACIÓN
-- ===================================================================

/*
PASOS POSTERIORES A LA MIGRACIÓN:

1. Verificar que todos los datos se migraron correctamente
2. Ejecutar pruebas de funcionalidad en la aplicación
3. Una vez confirmado que todo funciona:
   - DROP TABLE detalle_ventas;
   - DROP TABLE ventas;

4. Actualizar documentación de base de datos
5. Informar al equipo sobre los nuevos nombres de tabla

NOTA: Las tablas antiguas (ventas, detalle_ventas) NO se eliminan automáticamente
por seguridad. Elimínelas manualmente después de verificar que todo funciona.
*/

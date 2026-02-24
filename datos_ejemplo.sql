-- ============================================
-- DATOS DE EJEMPLO PARA BOUTIQUE DE UNIFORMES
-- UNIDAD EDUCATIVA 16 DE JUNIO - MACHALA, ECUADOR
-- ============================================
-- Script para insertar datos de ejemplo en MySQL
-- Ejecutar después de crear las tablas y los roles iniciales

-- Seleccionar la base de datos
USE cuartoa;

-- ============================================
-- PROVEEDORES
-- ============================================
INSERT INTO proveedores (nombre, nit, email, telefono, direccion, ciudad, contacto, fecha_registro, activo, created_at, created_by) VALUES
('Textiles Andinos S.A.', '0992456789001', 'ventas@textilesandinos.com.ec', '0987654321', 'Av. 25 de Junio y Colón', 'Machala', 'María Rodríguez', NOW(), true, NOW(), 'admin'),
('Confecciones El Oro Ltda.', '0791234567001', 'comercial@confeccioneseloro.ec', '0996123456', 'Calle Bolívar 456', 'Machala', 'Carlos Mendoza', NOW(), true, NOW(), 'admin'),
('Uniformes Escolares Costa', '0890123789001', 'info@uniformescosta.com.ec', '0983456789', 'Av. Rocafuerte 123', 'Machala', 'Ana Morales', NOW(), true, NOW(), 'admin'),
('Distribuidora Textil Machala', '0792567890001', 'pedidos@textilmachala.ec', '0991234567', 'Calle 9 de Mayo 789', 'Machala', 'Luis Herrera', NOW(), true, NOW(), 'admin'),
('Manufactura El Oro Premium', '0893456789001', 'ventas@elotextil.com.ec', '0989876543', 'Zona Industrial Machala', 'Machala', 'Patricia Silva', NOW(), true, NOW(), 'admin'),
('Confecciones Estudiantiles SA', '0794567890001', 'info@estudiantiles.ec', '0987123456', 'Av. Ferroviaria 567', 'Machala', 'Jorge López', NOW(), true, NOW(), 'admin'),
('Textiles Unión Orense', '0895678901001', 'ventas@unionorense.ec', '0992567890', 'Calle Sucre 234', 'Machala', 'Sandra Castro', NOW(), true, NOW(), 'admin');

-- ============================================
-- CLIENTES
-- ============================================
-- Eliminando datos de ejemplo de clientes
DELETE FROM clientes;

-- ============================================
-- EMPLEADOS
-- ============================================
INSERT INTO empleados (nombre, apellido, documento, email, telefono, direccion, ciudad, cargo, salario, fecha_contratacion, activo, created_at, created_by) VALUES
('Carmen Rosa', 'Vega Moreno', '0705123456', 'carmen.vega@boutiqueuniformes.com', '0987654321', 'Av. Bolívar 456', 'Machala', 'Vendedor Senior', 800.00, '2023-01-15', true, NOW(), 'admin'),
('Roberto Carlos', 'Jiménez López', '0704987654', 'roberto.jimenez@boutiqueuniformes.com', '0996123456', 'Calle Sucre 234', 'Machala', 'Vendedor', 700.00, '2023-03-20', true, NOW(), 'admin'),
('Claudia Patricia', 'Sánchez Rivera', '0706456789', 'claudia.sanchez@boutiqueuniformes.com', '0983456789', 'Cdla. Las Palmeras Mz. 8 Villa 2', 'Machala', 'Cajero', 650.00, '2023-05-10', true, NOW(), 'admin'),
('Fernando José', 'Torres Gómez', '0703123456', 'fernando.torres@boutiqueuniformes.com', '0991234567', 'Av. 25 de Junio 789', 'Machala', 'Vendedor', 700.00, '2023-07-25', true, NOW(), 'admin'),
('Diana Marcela', 'Castillo Pérez', '0702987654', 'diana.castillo@boutiqueuniformes.com', '0989876543', 'Calle 9 de Mayo 567', 'Machala', 'Vendedor Senior', 800.00, '2023-09-12', true, NOW(), 'admin'),
('Miguel Ángel', 'Ordóñez Ruiz', '0707654321', 'miguel.ordonez@boutiqueuniformes.com', '0987123456', 'Av. Rocafuerte 345', 'Machala', 'Vendedor', 700.00, '2024-01-10', true, NOW(), 'admin'),
('Gabriela', 'Morocho Castro', '0708123456', 'gabriela.morocho@boutiqueuniformes.com', '0992567890', 'Cdla. El Recreo Mz. 12 Villa 7', 'Machala', 'Cajero', 650.00, '2024-03-15', true, NOW(), 'admin');

-- ============================================
-- UNIFORMES PARA UNIDAD EDUCATIVA 16 DE JUNIO
-- ============================================

-- UNIFORMES DE DIARIO
INSERT INTO uniformes (codigo, nombre, descripcion, categoria, talla, color, precio, stock_actual, stock_minimo, proveedor_id, activo, created_at, created_by) VALUES
('UE16J-001', 'Camisa Blanca Diario', 'Camisa blanca manga larga - Unidad Educativa 16 de Junio', 'Escolar Diario', 'S', 'Blanco', 18.50, 50, 10, 1, true, NOW(), 'admin'),
('UE16J-002', 'Camisa Blanca Diario', 'Camisa blanca manga larga - Unidad Educativa 16 de Junio', 'Escolar Diario', 'M', 'Blanco', 19.00, 60, 10, 1, true, NOW(), 'admin'),
('UE16J-003', 'Pantalón Azul Diario', 'Pantalón azul marino - Unidad Educativa 16 de Junio', 'Escolar Diario', 'S', 'Azul Marino', 22.00, 35, 8, 1, true, NOW(), 'admin'),
('UE16J-004', 'Pantalón Azul Diario', 'Pantalón azul marino - Unidad Educativa 16 de Junio', 'Escolar Diario', 'M', 'Azul Marino', 23.00, 45, 8, 1, true, NOW(), 'admin'),
('UE16J-005', 'Falda Azul Diario', 'Falda azul marino plisada - Unidad Educativa 16 de Junio', 'Escolar Diario', 'S', 'Azul Marino', 20.00, 25, 8, 1, true, NOW(), 'admin'),
('UE16J-006', 'Falda Azul Diario', 'Falda azul marino plisada - Unidad Educativa 16 de Junio', 'Escolar Diario', 'M', 'Azul Marino', 21.00, 35, 8, 1, true, NOW(), 'admin'),
('UE16J-007', 'Suéter Azul', 'Suéter azul marino con escudo UE 16 de Junio', 'Escolar Diario', 'M', 'Azul Marino', 25.00, 20, 5, 1, true, NOW(), 'admin');

-- ============================================
-- VENTAS CON DETALLES
-- ============================================

-- Venta 1
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-001', 1, 1, '2024-07-01 10:30:00', 75.00, 3.75, 8.55, 79.80, 'COMPLETADA', 'EFECTIVO', '2024-07-01 10:30:00', 'carmen.vega');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(1, 1, 2, 18.50, 37.00, '2024-07-01 10:30:00', 'carmen.vega'),
(1, 3, 2, 22.00, 44.00, '2024-07-01 10:30:00', 'carmen.vega');

-- Venta 2
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-002', 2, 2, '2024-07-02 14:15:00', 42.00, 0.00, 5.04, 47.04, 'COMPLETADA', 'TARJETA', '2024-07-02 14:15:00', 'roberto.jimenez');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(2, 2, 1, 19.00, 19.00, '2024-07-02 14:15:00', 'roberto.jimenez'),
(2, 4, 1, 23.00, 23.00, '2024-07-02 14:15:00', 'roberto.jimenez');

-- Venta 3
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-003', 3, 1, '2024-07-03 16:45:00', 86.00, 4.30, 9.80, 91.50, 'COMPLETADA', 'TRANSFERENCIA', '2024-07-03 16:45:00', 'carmen.vega');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(3, 5, 2, 20.00, 40.00, '2024-07-03 16:45:00', 'carmen.vega'),
(3, 6, 1, 21.00, 21.00, '2024-07-03 16:45:00', 'carmen.vega'),
(3, 7, 1, 25.00, 25.00, '2024-07-03 16:45:00', 'carmen.vega');

-- Venta 4
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-004', 4, 4, '2024-07-05 11:20:00', 59.00, 2.95, 6.73, 62.78, 'COMPLETADA', 'EFECTIVO', '2024-07-05 11:20:00', 'fernando.torres');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(4, 1, 1, 18.50, 18.50, '2024-07-05 11:20:00', 'fernando.torres'),
(4, 3, 1, 22.00, 22.00, '2024-07-05 11:20:00', 'fernando.torres'),
(4, 2, 1, 19.00, 19.00, '2024-07-05 11:20:00', 'fernando.torres');

-- Venta 5
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-005', 5, 5, '2024-07-06 09:30:00', 65.00, 0.00, 7.80, 72.80, 'COMPLETADA', 'TARJETA', '2024-07-06 09:30:00', 'diana.castillo');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(5, 4, 2, 23.00, 46.00, '2024-07-06 09:30:00', 'diana.castillo'),
(5, 2, 1, 19.00, 19.00, '2024-07-06 09:30:00', 'diana.castillo');

-- Venta 6
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-006', 6, 6, '2024-07-07 15:20:00', 70.00, 3.50, 7.98, 74.48, 'COMPLETADA', 'EFECTIVO', '2024-07-07 15:20:00', 'miguel.ordonez');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(6, 5, 1, 20.00, 20.00, '2024-07-07 15:20:00', 'miguel.ordonez'),
(6, 7, 2, 25.00, 50.00, '2024-07-07 15:20:00', 'miguel.ordonez');

-- Venta 7
INSERT INTO ventas (numero_factura, cliente_id, vendedor_id, fecha_venta, subtotal, descuento, impuesto, total, estado, metodo_pago, created_at, created_by) VALUES
('FACT-2024-007', 7, 7, '2024-07-08 11:45:00', 81.50, 4.08, 9.30, 86.72, 'COMPLETADA', 'TRANSFERENCIA', '2024-07-08 11:45:00', 'gabriela.morocho');

INSERT INTO detalle_ventas (venta_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(7, 1, 2, 18.50, 37.00, '2024-07-08 11:45:00', 'gabriela.morocho'),
(7, 6, 2, 21.00, 42.00, '2024-07-08 11:45:00', 'gabriela.morocho');

-- ============================================
-- PEDIDOS A PROVEEDORES
-- ============================================

-- Pedido 1
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-001', 1, '2024-06-15', '2024-06-30', 925.00, 'ENTREGADO', 'Pedido para inicio de año escolar UE 16 de Junio', '2024-06-15 08:00:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_proveedor_id, descripcion, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(1, 'Camisa Blanca Diario UE16J-001', 50, 9.25, 462.50, '2024-06-15 08:00:00', 'admin'),
(1, 'Camisa Blanca Diario UE16J-002', 50, 9.50, 475.00, '2024-06-15 08:00:00', 'admin');

-- Pedido 2
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-002', 2, '2024-06-20', '2024-07-05', 675.00, 'ENTREGADO', 'Uniformes para estudiantes nuevos', '2024-06-20 10:30:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(2, 3, 30, 11.00, 330.00, '2024-06-20 10:30:00', 'admin'),
(2, 4, 30, 11.50, 345.00, '2024-06-20 10:30:00', 'admin');

-- Pedido 3
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-003', 3, '2024-07-01', '2024-07-15', 515.00, 'ENTREGADO', 'Faldas para estudiantes nuevas', '2024-07-01 14:00:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(3, 5, 25, 10.00, 250.00, '2024-07-01 14:00:00', 'admin'),
(3, 6, 25, 10.60, 265.00, '2024-07-01 14:00:00', 'admin');

-- Pedido 4
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-004', 4, '2024-07-05', '2024-07-20', 500.00, 'ENTREGADO', 'Suéteres para temporada fría', '2024-07-05 09:00:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(4, 7, 40, 12.50, 500.00, '2024-07-05 09:00:00', 'admin');

-- Pedido 5
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-005', 5, '2024-07-08', '2024-07-22', 760.00, 'PENDIENTE', 'Reposición de camisas blancas', '2024-07-08 11:30:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(5, 1, 40, 9.25, 370.00, '2024-07-08 11:30:00', 'admin'),
(5, 2, 40, 9.75, 390.00, '2024-07-08 11:30:00', 'admin');

-- Pedido 6
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-006', 6, '2024-07-10', '2024-07-25', 690.00, 'PENDIENTE', 'Pantalones para segundo semestre', '2024-07-10 15:00:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(6, 3, 30, 11.00, 330.00, '2024-07-10 15:00:00', 'admin'),
(6, 4, 30, 12.00, 360.00, '2024-07-10 15:00:00', 'admin');

-- Pedido 7
INSERT INTO pedidos_proveedor (numero_pedido, proveedor_id, fecha_pedido, fecha_entrega_esperada, total, estado, observaciones, created_at, created_by) VALUES
('PED-2024-007', 7, '2024-07-12', '2024-07-27', 425.00, 'PENDIENTE', 'Faldas para estudiantes de intercambio', '2024-07-12 08:45:00', 'admin');

INSERT INTO detalles_pedido_proveedor (pedido_id, uniforme_id, cantidad, precio_unitario, subtotal, created_at, created_by) VALUES
(7, 5, 20, 10.25, 205.00, '2024-07-12 08:45:00', 'admin'),
(7, 6, 20, 11.00, 220.00, '2024-07-12 08:45:00', 'admin');

-- ============================================
-- ASISTENCIAS DE EMPLEADOS
-- ============================================
INSERT INTO asistencias (empleado_id, fecha, hora_entrada, hora_salida, horas_trabajadas, observaciones, created_at, created_by) VALUES
-- Asistencias de Carmen Rosa (empleado_id: 1)
(1, '2024-07-01', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-01 17:00:00', 'sistema'),
(1, '2024-07-02', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-02 17:00:00', 'sistema'),
(1, '2024-07-03', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-03 17:00:00', 'sistema'),
(1, '2024-07-04', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-04 17:00:00', 'sistema'),
(1, '2024-07-05', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-05 17:00:00', 'sistema'),
(1, '2024-07-08', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-08 17:00:00', 'sistema'),
(1, '2024-07-09', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-09 17:00:00', 'sistema'),

-- Asistencias de Roberto Carlos (empleado_id: 2)
(2, '2024-07-01', '08:30:00', '17:30:00', 8.0, 'Llegada tardía', '2024-07-01 17:30:00', 'sistema'),
(2, '2024-07-02', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-02 17:00:00', 'sistema'),
(2, '2024-07-03', '08:15:00', '17:15:00', 8.0, 'Llegada tardía', '2024-07-03 17:15:00', 'sistema'),
(2, '2024-07-04', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-04 17:00:00', 'sistema'),
(2, '2024-07-05', '08:00:00', '16:00:00', 7.0, 'Salida temprana autorizada', '2024-07-05 16:00:00', 'sistema'),
(2, '2024-07-08', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-08 17:00:00', 'sistema'),
(2, '2024-07-09', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-09 17:00:00', 'sistema'),

-- Asistencias de Claudia Patricia (empleado_id: 3)
(3, '2024-07-01', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-01 18:00:00', 'sistema'),
(3, '2024-07-02', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-02 18:00:00', 'sistema'),
(3, '2024-07-03', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-03 18:00:00', 'sistema'),
(3, '2024-07-04', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-04 18:00:00', 'sistema'),
(3, '2024-07-05', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-05 18:00:00', 'sistema'),
(3, '2024-07-08', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-08 18:00:00', 'sistema'),
(3, '2024-07-09', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-09 18:00:00', 'sistema'),

-- Asistencias de Fernando José (empleado_id: 4)
(4, '2024-07-01', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-01 17:00:00', 'sistema'),
(4, '2024-07-02', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-02 17:00:00', 'sistema'),
(4, '2024-07-03', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-03 17:00:00', 'sistema'),
(4, '2024-07-05', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-05 17:00:00', 'sistema'),
(4, '2024-07-08', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-08 17:00:00', 'sistema'),
(4, '2024-07-09', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-09 17:00:00', 'sistema'),
(4, '2024-07-10', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-10 17:00:00', 'sistema'),

-- Asistencias de Diana Marcela (empleado_id: 5)
(5, '2024-07-01', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-01 17:00:00', 'sistema'),
(5, '2024-07-02', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-02 17:00:00', 'sistema'),
(5, '2024-07-03', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-03 17:00:00', 'sistema'),
(5, '2024-07-04', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-04 17:00:00', 'sistema'),
(5, '2024-07-05', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-05 17:00:00', 'sistema'),
(5, '2024-07-08', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-08 17:00:00', 'sistema'),
(5, '2024-07-09', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-09 17:00:00', 'sistema'),

-- Asistencias de Miguel Ángel (empleado_id: 6)
(6, '2024-07-01', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-01 17:00:00', 'sistema'),
(6, '2024-07-02', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-02 17:00:00', 'sistema'),
(6, '2024-07-03', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-03 17:00:00', 'sistema'),
(6, '2024-07-04', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-04 17:00:00', 'sistema'),
(6, '2024-07-05', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-05 17:00:00', 'sistema'),
(6, '2024-07-08', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-08 17:00:00', 'sistema'),
(6, '2024-07-09', '08:00:00', '17:00:00', 8.0, 'Jornada completa', '2024-07-09 17:00:00', 'sistema'),

-- Asistencias de Gabriela (empleado_id: 7)
(7, '2024-07-01', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-01 18:00:00', 'sistema'),
(7, '2024-07-02', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-02 18:00:00', 'sistema'),
(7, '2024-07-03', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-03 18:00:00', 'sistema'),
(7, '2024-07-04', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-04 18:00:00', 'sistema'),
(7, '2024-07-05', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-05 18:00:00', 'sistema'),
(7, '2024-07-08', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-08 18:00:00', 'sistema'),
(7, '2024-07-09', '09:00:00', '18:00:00', 8.0, 'Jornada completa', '2024-07-09 18:00:00', 'sistema');

-- ============================================
-- REGISTROS DE AUDITORÍA
-- ============================================
INSERT INTO auditorias (tabla_afectada, operacion, registro_id, usuario, fecha_operacion, valores_anteriores, valores_nuevos, created_at) VALUES
('ventas', 'INSERT', 1, 'carmen.vega', '2024-07-01 10:30:00', NULL, '{"numero_factura":"FACT-2024-001","total":79.80,"estado":"COMPLETADA"}', '2024-07-01 10:30:00'),
('ventas', 'INSERT', 2, 'roberto.jimenez', '2024-07-02 14:15:00', NULL, '{"numero_factura":"FACT-2024-002","total":47.04,"estado":"COMPLETADA"}', '2024-07-02 14:15:00'),
('ventas', 'INSERT', 3, 'carmen.vega', '2024-07-03 16:45:00', NULL, '{"numero_factura":"FACT-2024-003","total":91.50,"estado":"COMPLETADA"}', '2024-07-03 16:45:00'),
('uniformes', 'UPDATE', 1, 'sistema', '2024-07-01 10:30:00', '{"stock_actual":50}', '{"stock_actual":48}', '2024-07-01 10:30:00'),
('uniformes', 'UPDATE', 3, 'sistema', '2024-07-01 10:30:00', '{"stock_actual":35}', '{"stock_actual":33}', '2024-07-01 10:30:00'),
('pedidos_proveedor', 'UPDATE', 1, 'admin', '2024-06-30 15:00:00', '{"estado":"PENDIENTE"}', '{"estado":"ENTREGADO"}', '2024-06-30 15:00:00'),
('pedidos_proveedor', 'UPDATE', 2, 'admin', '2024-07-05 16:30:00', '{"estado":"PENDIENTE"}', '{"estado":"ENTREGADO"}', '2024-07-05 16:30:00');

-- ============================================
-- RESUMEN DE DATOS INSERTADOS
-- ============================================
SELECT 'RESUMEN DE DATOS INSERTADOS' as mensaje;
SELECT 'Proveedores insertados:' as tabla, COUNT(*) as cantidad FROM proveedores
UNION ALL
SELECT 'Clientes insertados:', COUNT(*) FROM clientes
UNION ALL
SELECT 'Empleados insertados:', COUNT(*) FROM empleados
UNION ALL
SELECT 'Uniformes insertados:', COUNT(*) FROM uniformes
UNION ALL
SELECT 'Ventas insertadas:', COUNT(*) FROM ventas
UNION ALL
SELECT 'Detalles de venta:', COUNT(*) FROM detalle_ventas
UNION ALL
SELECT 'Pedidos a proveedores:', COUNT(*) FROM pedidos_proveedor
UNION ALL
SELECT 'Detalles de pedidos:', COUNT(*) FROM detalles_pedido_proveedor
UNION ALL
SELECT 'Asistencias registradas:', COUNT(*) FROM asistencias
UNION ALL
SELECT 'Registros de auditoría:', COUNT(*) FROM auditorias;
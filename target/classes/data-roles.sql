-- Script para inicializar los roles en la base de datos MySQL
-- Ejecutar después de crear las tablas

-- Crear roles si no existen
INSERT IGNORE INTO roles (nombre) VALUES ('ADMINISTRADOR');
INSERT IGNORE INTO roles (nombre) VALUES ('EMPLEADO');

-- Verificar que los roles se crearon correctamente
SELECT 'Roles creados:' as mensaje;
SELECT * FROM roles;

-- Opcional: Crear usuario administrador por defecto
-- Contraseña: admin123 (encriptada con BCrypt)
INSERT IGNORE INTO usuarios (username, email, password, nombre, apellido, activo, fecha_creacion) 
VALUES ('admin', 'admin@boutiqueuniformes.com', '$2a$10$DOwVJZHprXfzqv6mz1urKOJVhD9.H6hVVXAARVFY9RlOGtQDgmHsK', 'Administrador', 'Sistema', true, NOW());

-- Crear usuario empleado de ejemplo
-- Contraseña: empleado123 (encriptada con BCrypt)
INSERT IGNORE INTO usuarios (username, email, password, nombre, apellido, activo, fecha_creacion) 
VALUES ('empleado', 'empleado@boutiqueuniformes.com', '$2a$10$N.wmKhNqVV.3yRqAl8Kxu.Pxc5fFQr5x7jH5fP3.7iXvK.1kDp0RK', 'Juan Carlos', 'Empleado', true, NOW());

-- Asignar rol de ADMINISTRADOR al usuario admin
INSERT IGNORE INTO usuario_roles (usuario_id, rol_id) 
SELECT u.id, r.id 
FROM usuarios u, roles r 
WHERE u.username = 'admin' AND r.nombre = 'ADMINISTRADOR';

-- Asignar rol de EMPLEADO al usuario empleado
INSERT IGNORE INTO usuario_roles (usuario_id, rol_id) 
SELECT u.id, r.id 
FROM usuarios u, roles r 
WHERE u.username = 'empleado' AND r.nombre = 'EMPLEADO';

-- Verificar las asignaciones
SELECT 'Usuarios creados con sus roles:' as mensaje;
SELECT u.username, u.nombre, u.apellido, r.nombre as rol
FROM usuarios u
JOIN usuario_roles ur ON u.id = ur.usuario_id
JOIN roles r ON ur.rol_id = r.id
WHERE u.username IN ('admin', 'empleado');

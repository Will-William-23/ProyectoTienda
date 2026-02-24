# 📋 MIGRACIÓN DE TABLAS: VENTAS → FACTURAS

## 🎯 Objetivo
Migrar la estructura de base de datos de `ventas`/`detalle_ventas` a `facturas`/`detalle_facturas` para una mejor claridad conceptual y mantenimiento del sistema de facturación.

## 📂 Archivos Creados

### 🆕 Nuevas Entidades
- `Factura.java` - Entidad principal para facturas
- `DetalleFactura.java` - Entidad para detalles de facturas
- `FacturaRepository.java` - Repositorio JPA para facturas
- `DetalleFacturaRepository.java` - Repositorio JPA para detalles
- `FacturaService.java` - Interface del servicio
- `FacturaServiceImpl.java` - Implementación del servicio

### 🔄 Archivos Actualizados
- `FacturaController.java` - Actualizado para usar nuevas entidades
- `PDFService.java` - Soporte para ambas entidades (Venta y Factura)
- `PDFServiceImpl.java` - Implementación para ambas entidades
- `EmailService.java` - Soporte para ambas entidades

### 📝 Scripts de Base de Datos
- `migracion_facturas.sql` - Script completo de migración

## 🚀 Pasos de Migración

### 1. Preparación
```bash
# Hacer backup de la base de datos actual
mysqldump -u usuario -p nombre_base_datos > backup_antes_migracion.sql
```

### 2. Ejecutar Migración
```sql
-- Ejecutar el archivo de migración
source migracion_facturas.sql;
```

### 3. Compilar Proyecto
```bash
# Compilar el proyecto Spring Boot
mvn clean compile
```

### 4. Verificar Migración
El script incluye consultas de verificación automática que mostrarán:
- Número de registros migrados
- Integridad de datos
- Resumen de facturas y detalles

## 📊 Estructura de Nuevas Tablas

### Tabla `facturas`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT AUTO_INCREMENT | ID único |
| numero_factura | VARCHAR(50) UNIQUE | Número de factura (FAC-001, FAC-002, etc.) |
| cliente_id | BIGINT | FK a clientes |
| vendedor_id | BIGINT | FK a empleados |
| fecha_factura | TIMESTAMP | Fecha de la factura |
| subtotal | DECIMAL(10,2) | Subtotal antes de impuestos |
| descuento | DECIMAL(10,2) | Descuento aplicado |
| impuesto | DECIMAL(10,2) | Impuesto (19%) |
| total | DECIMAL(10,2) | Total final |
| estado | ENUM | PENDIENTE, COMPLETADA, CANCELADA, ANULADA |
| observaciones | TEXT | Observaciones adicionales |
| created_at, updated_at | TIMESTAMP | Auditoría |
| created_by, updated_by | VARCHAR(100) | Auditoría |

### Tabla `detalle_facturas`
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT AUTO_INCREMENT | ID único |
| factura_id | BIGINT | FK a facturas |
| uniforme_id | BIGINT | FK a uniformes |
| cantidad | INT | Cantidad vendida |
| precio_unitario | DECIMAL(10,2) | Precio por unidad |
| subtotal | DECIMAL(10,2) | Total de la línea |
| descuento_linea | DECIMAL(10,2) | Descuento por línea |
| created_at, updated_at | TIMESTAMP | Auditoría |
| created_by, updated_by | VARCHAR(100) | Auditoría |

## 🔧 Funcionalidades Implementadas

### ✅ Controller (FacturaController)
- ✅ Listar facturas con paginación
- ✅ Buscar facturas por criterios
- ✅ Ver detalle de factura
- ✅ Crear nueva factura
- ✅ Editar factura (solo ADMINISTRADOR)
- ✅ Cancelar/Anular factura (solo ADMINISTRADOR)
- ✅ Generar PDF de factura
- ✅ Enviar factura por correo
- ✅ Auto-incremento de números de factura

### ✅ Service Layer
- ✅ Procesamiento completo de facturas
- ✅ Validaciones de negocio
- ✅ Cálculo automático de totales
- ✅ Generación de números consecutivos
- ✅ Integración con email y PDF

### ✅ Repository Layer
- ✅ Consultas optimizadas con JOIN FETCH
- ✅ Búsquedas avanzadas
- ✅ Prevención de LazyInitializationException

## 🔐 Permisos y Seguridad
- **ADMINISTRADOR**: Acceso completo (crear, leer, editar, eliminar)
- **EMPLEADO**: Solo crear y leer facturas

## 🎨 Características Especiales

### 📄 Generación de PDF
- PDF profesional con diseño corporativo
- Información completa de cliente y vendedor
- Tabla detallada de productos
- Cálculos de impuestos y totales
- Observaciones personalizadas

### 📧 Envío por Email
- Soporte para envío simple
- Envío con PDF adjunto
- Integración con configuración dinámica de email

### 🔢 Numeración Automática
- Formato: FAC-001, FAC-002, FAC-003...
- Auto-incremento inteligente
- Manejo de casos edge

## 📋 Checklist Post-Migración

### ✅ Tareas Completadas
- [x] Crear nuevas entidades
- [x] Crear repositories
- [x] Crear services
- [x] Actualizar controller
- [x] Soporte para PDF
- [x] Soporte para email
- [x] Script de migración
- [x] Datos de ejemplo

### 🔄 Próximos Pasos
- [ ] Ejecutar script de migración en base de datos
- [ ] Compilar y probar aplicación
- [ ] Verificar funcionalidad de facturas
- [ ] Probar generación de PDF
- [ ] Probar envío de emails
- [ ] Eliminar tablas antiguas (ventas, detalle_ventas)

## ⚠️ Notas Importantes

1. **Compatibilidad**: El sistema mantiene compatibilidad temporal con entidades Venta
2. **Backup**: SIEMPRE hacer backup antes de ejecutar la migración
3. **Tablas Antiguas**: Las tablas `ventas` y `detalle_ventas` NO se eliminan automáticamente
4. **Testing**: Probar exhaustivamente antes de eliminar tablas antiguas

## 🐛 Resolución de Problemas

### Error de Compilación
```bash
# Si hay errores de compilación, ejecutar:
mvn clean install -DskipTests
```

### Error de Base de Datos
```sql
-- Verificar que las FK existan
SELECT * FROM information_schema.table_constraints 
WHERE table_name IN ('facturas', 'detalle_facturas');
```

### Error de Permisos
- Verificar que el usuario de BD tenga permisos CREATE, ALTER, INSERT
- Verificar configuración de SecurityUtils

## 🎉 Resultado Final

Después de la migración tendrás:
- ✅ Sistema moderno de facturas
- ✅ Mejor organización de datos
- ✅ Funcionalidad completa mantenida
- ✅ Mejores nombres de tablas
- ✅ Estructura más clara y mantenible

---

**¡La migración está lista para ejecutarse!** 🚀

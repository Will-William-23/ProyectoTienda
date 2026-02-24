/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.boutique.uniformes.service;


import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.DetalleVenta;
import com.boutique.uniformes.domain.Uniforme;
import com.boutique.uniformes.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class VentaServiceImpl implements VentaService {

    private static final Logger logger = LoggerFactory.getLogger(VentaServiceImpl.class);
    
    private final VentaRepository ventaRepository;
    private final UniformeService uniformeService;
    private final EmailService emailService;
    private final PDFService pdfService;

    @Override
    public Venta procesarVenta(Venta venta) {
        // Validar stock disponible
        for (DetalleVenta detalle : venta.getDetalles()) {
            if (detalle.getUniforme().getStockActual() < detalle.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + detalle.getUniforme().getNombre());
            }
        }

        // Calcular totales
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleVenta detalle : venta.getDetalles()) {
            detalle.setPrecioUnitario(detalle.getUniforme().getPrecio());
            detalle.setSubtotal(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())));
            subtotal = subtotal.add(detalle.getSubtotal());
            detalle.setVenta(venta);
        }

        venta.setSubtotal(subtotal);
        venta.setImpuesto(subtotal.multiply(BigDecimal.valueOf(0.19))); // IVA 19%
        venta.setTotal(venta.getSubtotal().add(venta.getImpuesto()).subtract(venta.getDescuento()));
        venta.setFechaVenta(LocalDateTime.now());
        venta.setEstado(Venta.EstadoVenta.COMPLETADA);
        
        // Generar número de factura automáticamente si no existe
        if (venta.getNumeroFactura() == null || venta.getNumeroFactura().isEmpty()) {
            venta.setNumeroFactura(generarProximoNumeroFactura());
        }

        // Guardar venta
        Venta ventaGuardada = ventaRepository.save(venta);

        // Reducir stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            uniformeService.reducirStock(detalle.getUniforme().getId(), detalle.getCantidad());
        }

        // Enviar confirmación de compra por correo electrónico
        try {
            enviarConfirmacionCompra(ventaGuardada.getId());
        } catch (Exception e) {
            logger.warn("No se pudo enviar confirmación de compra por correo para venta ID: {}", ventaGuardada.getId(), e);
        }

        return ventaGuardada;
    }

    @Override
    @Transactional(readOnly = true)
    public Venta obtenerVentaPorId(Long id) {
        return ventaRepository.findByIdWithAllRelations(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Venta obtenerVentaPorNumeroFactura(String numeroFactura) {
        return ventaRepository.findByNumeroFactura(numeroFactura)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con número de factura: " + numeroFactura));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Venta> obtenerVentasPaginadas(Pageable pageable) {
        return ventaRepository.findAllWithClienteAndVendedor(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Venta> buscarVentas(String buscar, Pageable pageable) {
        return ventaRepository.findWithClienteAndVendedorByBuscar(buscar, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Venta> obtenerVentasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        return ventaRepository.findWithClienteAndVendedorByFechaVentaBetween(inicio, fin, pageable);
    }

    @Override
    public void cancelarVenta(Long id) {
        Venta venta = obtenerVentaPorId(id);
        if (venta.getEstado() == Venta.EstadoVenta.CANCELADA) {
            throw new RuntimeException("La venta ya está cancelada");
        }

        // Restaurar stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            uniformeService.actualizarStock(
                detalle.getUniforme().getId(),
                detalle.getUniforme().getStockActual() + detalle.getCantidad()
            );
        }

        venta.setEstado(Venta.EstadoVenta.CANCELADA);
        ventaRepository.save(venta);
    }

    @Override
    @Transactional
    public Venta actualizarVenta(Venta venta) {
        // Verificar que la venta existe
        Venta ventaExistente = ventaRepository.findById(venta.getId())
            .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + venta.getId()));
        
        // Verificar que no esté cancelada
        if (ventaExistente.getEstado() == Venta.EstadoVenta.CANCELADA) {
            throw new RuntimeException("No se puede editar una venta cancelada");
        }
        
        // Restaurar stock de la venta original
        for (DetalleVenta detalle : ventaExistente.getDetalles()) {
            uniformeService.actualizarStock(
                detalle.getUniforme().getId(),
                detalle.getUniforme().getStockActual() + detalle.getCantidad()
            );
        }
        
        // Validar stock para los nuevos productos
        for (DetalleVenta detalle : venta.getDetalles()) {
            if (detalle.getUniforme().getStockActual() < detalle.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + detalle.getUniforme().getNombre());
            }
        }
        
        // Calcular totales
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleVenta detalle : venta.getDetalles()) {
            detalle.setPrecioUnitario(detalle.getUniforme().getPrecio());
            detalle.setSubtotal(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad())));
            subtotal = subtotal.add(detalle.getSubtotal());
            detalle.setVenta(venta);
        }
        
        venta.setSubtotal(subtotal);
        venta.setImpuesto(subtotal.multiply(BigDecimal.valueOf(0.19))); // IVA 19%
        venta.setTotal(venta.getSubtotal().add(venta.getImpuesto()).subtract(venta.getDescuento()));
        
        // Mantener datos originales importantes
        venta.setNumeroFactura(ventaExistente.getNumeroFactura());
        venta.setFechaVenta(ventaExistente.getFechaVenta());
        venta.setVendedor(ventaExistente.getVendedor());
        
        // Guardar venta actualizada
        Venta ventaActualizada = ventaRepository.save(venta);
        
        // Reducir stock con los nuevos productos
        for (DetalleVenta detalle : venta.getDetalles()) {
            uniformeService.reducirStock(detalle.getUniforme().getId(), detalle.getCantidad());
        }
        
        return ventaActualizada;
    }

    @Override
    @Transactional
    public void eliminarVenta(Long id) {
        Venta venta = ventaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
        
        // Restaurar stock
        for (DetalleVenta detalle : venta.getDetalles()) {
            uniformeService.actualizarStock(
                detalle.getUniforme().getId(),
                detalle.getUniforme().getStockActual() + detalle.getCantidad()
            );
        }
        
        // Eliminar venta
        ventaRepository.delete(venta);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calcularVentasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        BigDecimal total = ventaRepository.sumTotalByFechaVentaBetween(inicio, fin);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarVentasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        return ventaRepository.countByFechaVentaBetween(inicio, fin);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerVentasUltimos7Dias() {
        return ventaRepository.findVentasUltimos7Dias();
    }

    @Override
    public Long contarVentas() {
        return ventaRepository.count();
    }
    
    @Override
    public void enviarFacturaPorCorreo(Long ventaId) {
        logger.info("Enviando factura por correo para venta ID: {}", ventaId);
        try {
            Venta venta = obtenerVentaPorId(ventaId);
            emailService.enviarFacturaPorCorreo(venta);
            logger.info("Factura enviada exitosamente por correo para venta ID: {}", ventaId);
        } catch (Exception e) {
            logger.error("Error enviando factura por correo para venta ID: {}", ventaId, e);
            throw new RuntimeException("Error enviando factura por correo: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void enviarFacturaConPDF(Long ventaId) {
        logger.info("Enviando factura con PDF para venta ID: {}", ventaId);
        try {
            Venta venta = obtenerVentaPorId(ventaId);
            var pdfContent = pdfService.generarFacturaPDF(venta);
            emailService.enviarFacturaConPDF(venta, pdfContent);
            logger.info("Factura con PDF enviada exitosamente para venta ID: {}", ventaId);
        } catch (Exception e) {
            logger.error("Error enviando factura con PDF para venta ID: {}", ventaId, e);
            throw new RuntimeException("Error enviando factura con PDF: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void enviarConfirmacionCompra(Long ventaId) {
        logger.info("Enviando confirmación de compra para venta ID: {}", ventaId);
        try {
            Venta venta = obtenerVentaPorId(ventaId);
            emailService.enviarConfirmacionCompra(venta);
            logger.info("Confirmación de compra enviada exitosamente para venta ID: {}", ventaId);
        } catch (Exception e) {
            logger.error("Error enviando confirmación de compra para venta ID: {}", ventaId, e);
            throw new RuntimeException("Error enviando confirmación de compra: " + e.getMessage(), e);
        }
    }
    
    @Override
    @Transactional
    public Venta guardarVenta(Venta venta) {
        logger.info("Guardando venta: {}", venta.getNumeroFactura());
        
        // Generar número de factura si no existe
        if (venta.getNumeroFactura() == null || venta.getNumeroFactura().isEmpty()) {
            venta.setNumeroFactura("FAC-" + System.currentTimeMillis());
        }
        
        // Establecer fecha si no existe
        if (venta.getFechaVenta() == null) {
            venta.setFechaVenta(LocalDateTime.now());
        }
        
        // Establecer estado inicial
        if (venta.getEstado() == null) {
            venta.setEstado(Venta.EstadoVenta.COMPLETADA);
        }
        
        // Validar y procesar detalles
        if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
            BigDecimal subtotal = BigDecimal.ZERO;
            
            for (DetalleVenta detalle : venta.getDetalles()) {
                // Verificar stock
                Uniforme uniforme = detalle.getUniforme();
                if (uniforme.getStockActual() < detalle.getCantidad()) {
                    throw new RuntimeException("Stock insuficiente para el producto: " + uniforme.getNombre());
                }
                
                // Calcular subtotal del detalle
                BigDecimal subtotalDetalle = detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(detalle.getCantidad()));
                detalle.setSubtotal(subtotalDetalle);
                detalle.setVenta(venta);
                
                subtotal = subtotal.add(subtotalDetalle);
                
                // Actualizar stock
                uniformeService.actualizarStock(uniforme.getId(), uniforme.getStockActual() - detalle.getCantidad());
            }
            
            // Calcular totales
            venta.setSubtotal(subtotal);
            BigDecimal impuesto = subtotal.multiply(BigDecimal.valueOf(0.12)); // 12% IVA
            venta.setImpuesto(impuesto);
            venta.setTotal(subtotal.add(impuesto));
        }
        
        Venta ventaGuardada = ventaRepository.save(venta);
        logger.info("Venta guardada exitosamente con ID: {}", ventaGuardada.getId());
        
        return ventaGuardada;
    }
    
    @Override
    @Transactional
    public void eliminarVentaFisicamente(Long id) {
        logger.info("Eliminando físicamente venta con ID: {}", id);
        
        Venta venta = obtenerVentaPorId(id);
        
        // Restaurar stock antes de eliminar
        for (DetalleVenta detalle : venta.getDetalles()) {
            uniformeService.actualizarStock(
                detalle.getUniforme().getId(),
                detalle.getUniforme().getStockActual() + detalle.getCantidad()
            );
        }
        
        ventaRepository.deleteById(id);
        logger.info("Venta eliminada físicamente con ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public String generarProximoNumeroFactura() {
        List<String> numerosFactura = ventaRepository.findAllNumeroFactura();
        
        if (!numerosFactura.isEmpty()) {
            // Tomar el primer elemento (más reciente)
            String ultimo = numerosFactura.get(0);
            
            // Extraer el número de la factura (asumiendo formato FAC-001, FAC-002, etc.)
            try {
                if (ultimo.startsWith("FAC-")) {
                    String numeroStr = ultimo.substring(4); // Quitar "FAC-"
                    int numero = Integer.parseInt(numeroStr);
                    return String.format("FAC-%03d", numero + 1);
                } else {
                    // Si no tiene el formato esperado, extraer números
                    String numeroStr = ultimo.replaceAll("[^0-9]", "");
                    if (!numeroStr.isEmpty()) {
                        int numero = Integer.parseInt(numeroStr);
                        return String.format("FAC-%03d", numero + 1);
                    }
                }
            } catch (NumberFormatException e) {
                logger.warn("No se pudo parsear el número de factura: " + ultimo);
            }
        }
        
        // Si no hay facturas previas o no se pudo parsear, empezar con 001
        return "FAC-001";
    }
}

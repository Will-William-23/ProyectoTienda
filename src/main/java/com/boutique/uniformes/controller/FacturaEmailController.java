package com.boutique.uniformes.controller;

import com.boutique.uniformes.service.VentaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/facturas")
public class FacturaEmailController {
    
    private static final Logger logger = LoggerFactory.getLogger(FacturaEmailController.class);
    
    @Autowired
    private VentaService ventaService;
    
    /**
     * Envía una factura por correo electrónico (solo HTML)
     */
    @PostMapping("/{ventaId}/enviar-email")
    public ResponseEntity<Map<String, Object>> enviarFacturaPorCorreo(@PathVariable Long ventaId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ventaService.enviarFacturaPorCorreo(ventaId);
            response.put("success", true);
            response.put("message", "Factura enviada exitosamente por correo electrónico");
            logger.info("Factura enviada por correo para venta ID: {}", ventaId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error enviando factura por correo: " + e.getMessage());
            logger.error("Error enviando factura por correo para venta ID: {}", ventaId, e);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Envía una factura por correo electrónico con PDF adjunto
     */
    @PostMapping("/{ventaId}/enviar-pdf")
    public ResponseEntity<Map<String, Object>> enviarFacturaConPDF(@PathVariable Long ventaId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ventaService.enviarFacturaConPDF(ventaId);
            response.put("success", true);
            response.put("message", "Factura con PDF enviada exitosamente por correo electrónico");
            logger.info("Factura con PDF enviada por correo para venta ID: {}", ventaId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error enviando factura con PDF por correo: " + e.getMessage());
            logger.error("Error enviando factura con PDF por correo para venta ID: {}", ventaId, e);
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Envía una confirmación de compra por correo electrónico
     */
    @PostMapping("/{ventaId}/enviar-confirmacion")
    public ResponseEntity<Map<String, Object>> enviarConfirmacionCompra(@PathVariable Long ventaId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            ventaService.enviarConfirmacionCompra(ventaId);
            response.put("success", true);
            response.put("message", "Confirmación de compra enviada exitosamente por correo electrónico");
            logger.info("Confirmación de compra enviada por correo para venta ID: {}", ventaId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error enviando confirmación de compra por correo: " + e.getMessage());
            logger.error("Error enviando confirmación de compra por correo para venta ID: {}", ventaId, e);
            return ResponseEntity.badRequest().body(response);
        }
    }
}

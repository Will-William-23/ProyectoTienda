package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.Factura;
import com.boutique.uniformes.service.FacturaService;
import com.boutique.uniformes.service.PDFService;
import com.boutique.uniformes.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.io.ByteArrayInputStream;

import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    @Autowired
    private FacturaService facturaService;

    @Autowired
    private PDFService pdfService;

    /**
     * Página principal de gestión de facturas - Lista todas las facturas
     */
    @GetMapping
    public String listarFacturas(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model) {
        if (!SecurityUtils.canRead("FACTURA")) {
            return "redirect:/dashboard?error=No tiene permisos para acceder a las facturas";
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<Factura> facturas = facturaService.obtenerFacturasPaginadas(pageable);
        model.addAttribute("facturas", facturas);
        // Aquí se muestra la vista de búsqueda/listado de facturas
        return "ventas/gestion-facturas";
    }
    
    /**
     * Mostrar formulario para crear una nueva factura/venta
     */
    @GetMapping("/nueva")
    public String nuevaFactura(Model model) {
        if (!SecurityUtils.canCreate("FACTURA")) {
            return "redirect:/facturas?error=No tiene permisos para crear facturas";
        }
        // Crear una nueva factura con número de factura automático
        Factura nuevaFactura = new Factura();
        nuevaFactura.setNumeroFactura(facturaService.generarProximoNumeroFactura());
        model.addAttribute("factura", nuevaFactura);
        // Aquí se muestra el formulario de nueva venta/factura
        return "ventas/factura";
    }

    /**
     * Buscar facturas por criterios
     */
    @GetMapping("/buscar")
    public String buscarFacturas(@RequestParam(required = false) String numeroFactura,
                                @RequestParam(required = false) String fechaInicio,
                                @RequestParam(required = false) String fechaFin,
                                @RequestParam(required = false) String buscar,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model) {
        
        if (!SecurityUtils.canRead("FACTURA")) {
            return "redirect:/dashboard?error=No tiene permisos para buscar facturas";
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Factura> facturas;
        
        // Buscar por número de factura específico
        if (numeroFactura != null && !numeroFactura.trim().isEmpty()) {
            try {
                Factura factura = facturaService.obtenerFacturaPorNumero(numeroFactura.trim());
                // Convertir la factura individual en una página
                facturas = new org.springframework.data.domain.PageImpl<>(
                    factura != null ? List.of(factura) : List.of(), 
                    pageable, 
                    factura != null ? 1 : 0
                );
                model.addAttribute("numeroFactura", numeroFactura);
            } catch (Exception e) {
                facturas = new org.springframework.data.domain.PageImpl<>(List.of(), pageable, 0);
                model.addAttribute("error", "Factura no encontrada");
                model.addAttribute("numeroFactura", numeroFactura);
            }
        }
        // Buscar por rango de fechas
        else if (fechaInicio != null && !fechaInicio.isEmpty() && fechaFin != null && !fechaFin.isEmpty()) {
            LocalDate inicio = LocalDate.parse(fechaInicio);
            LocalDate fin = LocalDate.parse(fechaFin);
            facturas = facturaService.obtenerFacturasEntreFechas(inicio, fin, pageable);
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);
        }
        // Buscar por término general (cliente, número, etc.)
        else if (buscar != null && !buscar.trim().isEmpty()) {
            facturas = facturaService.buscarFacturas(buscar.trim(), pageable);
            model.addAttribute("buscar", buscar);
        }
        // Si no hay criterios, mostrar todas
        else {
            facturas = facturaService.obtenerFacturasPaginadas(pageable);
        }
        
        model.addAttribute("facturas", facturas);
        return "ventas/gestion-facturas";
    }

    /**
     * Ver detalle de una factura específica
     */
    @GetMapping("/{id}")
    public String verFactura(@PathVariable Long id, Model model) {
        try {
            Factura factura = facturaService.obtenerFacturaPorId(id);
            model.addAttribute("factura", factura);
            return "ventas/factura";
        } catch (Exception e) {
            model.addAttribute("error", "Factura no encontrada");
            return "redirect:/facturas";
        }
    }

    /**
     * Enviar factura por correo electrónico
     */
    @PostMapping("/{id}/enviar-email")
    @ResponseBody
    public String enviarFacturaPorCorreo(@PathVariable Long id) {
        try {
            facturaService.enviarFacturaPorCorreo(id);
            return "Factura enviada exitosamente por correo electrónico";
        } catch (Exception e) {
            return "Error enviando factura por correo: " + e.getMessage();
        }
    }

    /**
     * Enviar factura con PDF por correo electrónico
     */
    @PostMapping("/{id}/enviar-pdf")
    @ResponseBody
    public String enviarFacturaConPDF(@PathVariable Long id) {
        try {
            facturaService.enviarFacturaConPDF(id);
            return "Factura con PDF enviada exitosamente por correo electrónico";
        } catch (Exception e) {
            return "Error enviando factura con PDF por correo: " + e.getMessage();
        }
    }

    /**
     * Eliminar (cancelar) una factura - Solo ADMINISTRADOR
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> eliminarFactura(@PathVariable Long id) {
        Map<String, String> response = new HashMap<>();
        try {
            if (!SecurityUtils.canDelete("FACTURA")) {
                response.put("error", "No tiene permisos para eliminar facturas");
                return ResponseEntity.status(403).body(response);
            }
            
            facturaService.cancelarFactura(id);
            response.put("success", "Factura cancelada correctamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Error al cancelar factura: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Actualizar una factura - Solo ADMINISTRADOR
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> actualizarFactura(@PathVariable Long id, @RequestBody com.boutique.uniformes.dto.FacturaDTO facturaDTO) {
        Map<String, String> response = new HashMap<>();
        try {
            if (!SecurityUtils.canEdit("FACTURA")) {
                response.put("error", "No tiene permisos para editar facturas");
                return ResponseEntity.status(403).body(response);
            }
            
            Factura factura = facturaService.obtenerFacturaPorId(id);
            // Actualizar campos permitidos
            factura.setDescuento(facturaDTO.descuento);
            factura.setEstado(Factura.EstadoFactura.valueOf(facturaDTO.estado));
            // Puedes agregar más campos según lo que permita tu lógica
            facturaService.actualizarFactura(factura);
            response.put("success", "Factura actualizada correctamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Error al actualizar factura: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Descargar factura en PDF
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarFacturaPDF(@PathVariable Long id) {
        try {
            Factura factura = facturaService.obtenerFacturaPorId(id);
            ByteArrayInputStream pdfStream = pdfService.generarFacturaPDF(factura);
            byte[] pdfBytes = pdfStream.readAllBytes();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "factura-" + factura.getNumeroFactura() + ".pdf");
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Mostrar formulario de edición de factura - Solo ADMINISTRADOR
     */
    @GetMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String editarFactura(@PathVariable Long id, Model model) {
        try {
            if (!SecurityUtils.canEdit("FACTURA")) {
                return "redirect:/facturas?error=No tiene permisos para editar facturas";
            }
            
            Factura factura = facturaService.obtenerFacturaPorId(id);
            model.addAttribute("factura", factura);
            model.addAttribute("modoEdicion", true);
            return "ventas/factura-form";
        } catch (Exception e) {
            model.addAttribute("error", "Factura no encontrada");
            return "redirect:/facturas";
        }
    }

    /**
     * Procesar la actualización de factura desde el formulario - Solo ADMINISTRADOR
     */
    @PostMapping("/{id}/actualizar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public String actualizarFacturaFormulario(@PathVariable Long id, 
                                            @ModelAttribute Factura facturaForm, 
                                            Model model) {
        try {
            if (!SecurityUtils.canEdit("FACTURA")) {
                return "redirect:/facturas?error=No tiene permisos para editar facturas";
            }
            
            Factura factura = facturaService.obtenerFacturaPorId(id);
            
            // Actualizar solo los campos editables
            factura.setEstado(facturaForm.getEstado());
            factura.setDescuento(facturaForm.getDescuento());
            
            // Recalcular totales si es necesario
            facturaService.actualizarFactura(factura);
            
            model.addAttribute("success", "Factura actualizada correctamente");
            return "redirect:/facturas";
        } catch (Exception e) {
            model.addAttribute("error", "Error al actualizar factura: " + e.getMessage());
            model.addAttribute("factura", facturaForm);
            model.addAttribute("modoEdicion", true);
            return "ventas/factura-form";
        }
    }
    
    /**
     * API endpoint para obtener el próximo número de factura
     */
    @GetMapping("/proximo-numero")
    @ResponseBody
    public ResponseEntity<Map<String, String>> obtenerProximoNumero() {
        Map<String, String> response = new HashMap<>();
        try {
            String proximoNumero = facturaService.generarProximoNumeroFactura();
            response.put("numeroFactura", proximoNumero);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "Error al generar número de factura: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

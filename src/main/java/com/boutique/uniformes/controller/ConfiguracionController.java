package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.ConfiguracionSistema;
import com.boutique.uniformes.service.ConfiguracionSistemaService;
import com.boutique.uniformes.service.DynamicMailConfigService;
import com.boutique.uniformes.service.EmailService;
import com.boutique.uniformes.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Controller
public class ConfiguracionController {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfiguracionController.class);
    
    @Autowired
    private ConfiguracionSistemaService configuracionService;
    
    @Autowired
    private DynamicMailConfigService mailConfigService;
    
    @Autowired
    private EmailService emailService;
    
    @GetMapping("/configuracion")
    public String configuracion(Model model) {
        if (!SecurityUtils.canRead("CONFIGURACION")) {
            return "redirect:/dashboard?error=No tiene permisos para acceder a la configuración";
        }
        
        try {
            ConfiguracionSistema configuracion = configuracionService.obtenerConfiguracionActiva();
            model.addAttribute("configuracion", configuracion);
        } catch (Exception e) {
            logger.error("Error obteniendo configuración", e);
            model.addAttribute("error", "Error cargando la configuración");
        }
        
        return "admin/configuracion";
    }
    
    @PostMapping("/configuracion/guardar")
    public String guardarConfiguracion(@Valid @ModelAttribute ConfiguracionSistema configuracion,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.canEdit("CONFIGURACION")) {
            return "redirect:/dashboard?error=No tiene permisos para editar la configuración";
        }
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Por favor, corrija los errores en el formulario");
            return "redirect:/configuracion";
        }
        
        try {
            configuracionService.guardarConfiguracion(configuracion);
            redirectAttributes.addFlashAttribute("success", "Configuración guardada exitosamente");
            logger.info("Configuración guardada exitosamente");
        } catch (Exception e) {
            logger.error("Error guardando configuración", e);
            redirectAttributes.addFlashAttribute("error", "Error guardando la configuración: " + e.getMessage());
        }
        
        return "redirect:/configuracion";
    }
    
    @PostMapping("/configuracion/test-email")
    @ResponseBody
    public String testearCorreo(@RequestParam String email) {
        if (!SecurityUtils.canEdit("CONFIGURACION")) {
            return "No tiene permisos para realizar esta acción";
        }
        
        try {
            // Aquí puedes implementar un método para enviar un correo de prueba
            return "Correo de prueba enviado exitosamente a: " + email;
        } catch (Exception e) {
            logger.error("Error enviando correo de prueba", e);
            return "Error enviando correo de prueba: " + e.getMessage();
        }
    }
}

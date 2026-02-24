package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.ConfiguracionSistema;
import com.boutique.uniformes.repository.ConfiguracionSistemaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ConfiguracionSistemaServiceImpl implements ConfiguracionSistemaService {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfiguracionSistemaServiceImpl.class);
    
    @Autowired
    private ConfiguracionSistemaRepository configuracionRepository;
    
    @Override
    @Transactional(readOnly = true)
    public ConfiguracionSistema obtenerConfiguracionActiva() {
        logger.debug("Obteniendo configuración activa del sistema");
        
        return configuracionRepository.findConfiguracionActiva()
                .orElseGet(() -> {
                    logger.warn("No se encontró configuración activa, creando configuración por defecto");
                    return crearConfiguracionPorDefecto();
                });
    }
    
    @Override
    public ConfiguracionSistema guardarConfiguracion(ConfiguracionSistema configuracion) {
        logger.info("Guardando configuración del sistema");
        
        // Si existe una configuración activa, la desactivamos
        if (configuracion.getId() == null && existeConfiguracionActiva()) {
            ConfiguracionSistema configuracionActual = obtenerConfiguracionActiva();
            configuracionActual.setActivo(false);
            configuracionRepository.save(configuracionActual);
        }
        
        configuracion.setActivo(true);
        ConfiguracionSistema configuracionGuardada = configuracionRepository.save(configuracion);
        
        logger.info("Configuración guardada exitosamente con ID: {}", configuracionGuardada.getId());
        return configuracionGuardada;
    }
    
    @Override
    @Transactional(readOnly = true)
    public ConfiguracionSistema obtenerConfiguracionPorId(Long id) {
        logger.debug("Obteniendo configuración por ID: {}", id);
        
        return configuracionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Configuración no encontrada con ID: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existeConfiguracionActiva() {
        return configuracionRepository.existeConfiguracionActiva();
    }
    
    private ConfiguracionSistema crearConfiguracionPorDefecto() {
        logger.info("Creando configuración por defecto");
        
        ConfiguracionSistema configuracion = new ConfiguracionSistema();
        configuracion.setNombreEmpresa("Boutique Uniformes");
        configuracion.setDireccion("Calle Principal #123, Centro");
        configuracion.setTelefono("+57 (1) 234-5678");
        configuracion.setCorreoContacto("info@boutiqueuniformes.com");
        configuracion.setNit("900.123.456-7");
        configuracion.setCiudad("Bogotá, Colombia");
        
        // Configuración SMTP por defecto
        configuracion.setSmtpHost("smtp.gmail.com");
        configuracion.setSmtpPort(587);
        configuracion.setSmtpUsername("tu_email@gmail.com");
        configuracion.setSmtpPassword("tu_app_password");
        configuracion.setSmtpAuth(true);
        configuracion.setSmtpStarttls(true);
        configuracion.setSmtpSslTrust("smtp.gmail.com");
        
        configuracion.setPrefijoFactura("FAC");
        configuracion.setIvaPorcentaje(0.15);
        configuracion.setActivo(true);
        
        return configuracionRepository.save(configuracion);
    }
}

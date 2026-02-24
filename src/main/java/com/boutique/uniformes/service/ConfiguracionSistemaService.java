package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.ConfiguracionSistema;

public interface ConfiguracionSistemaService {
    
    /**
     * Obtiene la configuración activa del sistema
     * @return La configuración activa
     */
    ConfiguracionSistema obtenerConfiguracionActiva();
    
    /**
     * Guarda o actualiza la configuración del sistema
     * @param configuracion La configuración a guardar
     * @return La configuración guardada
     */
    ConfiguracionSistema guardarConfiguracion(ConfiguracionSistema configuracion);
    
    /**
     * Obtiene la configuración por ID
     * @param id El ID de la configuración
     * @return La configuración encontrada
     */
    ConfiguracionSistema obtenerConfiguracionPorId(Long id);
    
    /**
     * Verifica si existe una configuración activa
     * @return true si existe una configuración activa
     */
    boolean existeConfiguracionActiva();
}

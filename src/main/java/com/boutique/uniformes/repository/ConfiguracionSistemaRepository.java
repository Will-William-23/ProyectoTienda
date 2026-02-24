package com.boutique.uniformes.repository;

import com.boutique.uniformes.domain.ConfiguracionSistema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfiguracionSistemaRepository extends JpaRepository<ConfiguracionSistema, Long> {
    
    /**
     * Obtiene la configuración activa del sistema
     * @return La configuración activa
     */
    @Query("SELECT c FROM ConfiguracionSistema c WHERE c.activo = true")
    Optional<ConfiguracionSistema> findConfiguracionActiva();
    
    /**
     * Verifica si existe una configuración activa
     * @return true si existe una configuración activa
     */
    @Query("SELECT COUNT(c) > 0 FROM ConfiguracionSistema c WHERE c.activo = true")
    boolean existeConfiguracionActiva();
}

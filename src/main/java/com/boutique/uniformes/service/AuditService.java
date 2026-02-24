package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Auditable;
import com.boutique.uniformes.security.SecurityUtils;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Servicio para manejar la auditoría automática de entidades
 * Establece automáticamente los campos created_at, created_by, updated_at, updated_by
 */
@Component
public class AuditService {

    /**
     * Configura los campos de auditoría para una nueva entidad (creación)
     * Establece created_at, created_by, updated_at, updated_by con la fecha/hora actual
     * y el usuario logueado
     */
    public void auditCreate(Auditable entity) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUsername();
        
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setCreatedBy(currentUser);
        entity.setUpdatedBy(currentUser);
    }

    /**
     * Configura los campos de auditoría para una entidad existente (actualización)
     * Solo actualiza updated_at y updated_by, preserva created_at y created_by
     */
    public void auditUpdate(Auditable entity) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUsername();
        
        entity.setUpdatedAt(now);
        entity.setUpdatedBy(currentUser);
    }

    /**
     * Obtiene el nombre del usuario actualmente autenticado
     * Si no hay usuario autenticado, retorna "sistema"
     */
    private String getCurrentUsername() {
        String username = SecurityUtils.getCurrentUsername();
        return username != null ? username : "sistema";
    }

    /**
     * Método utilitario para configurar auditoría en @PrePersist
     * Úsalo en los métodos @PrePersist de las entidades
     */
    public static void setAuditFieldsOnCreate(Auditable entity) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUsernameStatic();
        
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(now);
        }
        if (entity.getCreatedBy() == null) {
            entity.setCreatedBy(currentUser);
        }
        entity.setUpdatedAt(now);
        entity.setUpdatedBy(currentUser);
    }

    /**
     * Método utilitario para configurar auditoría en @PreUpdate
     * Úsalo en los métodos @PreUpdate de las entidades
     */
    public static void setAuditFieldsOnUpdate(Auditable entity) {
        LocalDateTime now = LocalDateTime.now();
        String currentUser = getCurrentUsernameStatic();
        
        entity.setUpdatedAt(now);
        entity.setUpdatedBy(currentUser);
    }

    /**
     * Versión estática para usar en entidades
     */
    private static String getCurrentUsernameStatic() {
        String username = SecurityUtils.getCurrentUsername();
        return username != null ? username : "sistema";
    }
}

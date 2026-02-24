package com.boutique.uniformes.domain;

import java.time.LocalDateTime;

/**
 * Interfaz base para entidades que requieren auditoría
 * Incluye campos estándar de auditoría: created_at, created_by, updated_at, updated_by
 */
public interface Auditable {
    
    LocalDateTime getCreatedAt();
    void setCreatedAt(LocalDateTime createdAt);
    
    LocalDateTime getUpdatedAt();
    void setUpdatedAt(LocalDateTime updatedAt);
    
    String getCreatedBy();
    void setCreatedBy(String createdBy);
    
    String getUpdatedBy();
    void setUpdatedBy(String updatedBy);
}

package com.boutique.uniformes.service;

import com.boutique.uniformes.security.SecurityUtils;
import org.springframework.stereotype.Service;

/**
 * Servicio para verificar permisos de usuarios
 * Puede ser usado en controladores y plantillas Thymeleaf
 */
@Service("permissionService")
public class PermissionService {

    /**
     * Verifica si el usuario actual puede crear registros para un módulo específico
     */
    public boolean canCreate(String module) {
        return SecurityUtils.canCreate(module);
    }

    /**
     * Verifica si el usuario actual puede crear registros
     */
    public boolean canCreate() {
        return SecurityUtils.canCreate();
    }

    /**
     * Verifica si el usuario actual puede editar registros para un módulo específico
     */
    public boolean canEdit(String module) {
        return SecurityUtils.canEdit(module);
    }

    /**
     * Verifica si el usuario actual puede editar registros
     */
    public boolean canEdit() {
        return SecurityUtils.canEdit();
    }

    /**
     * Verifica si el usuario actual puede eliminar registros para un módulo específico
     */
    public boolean canDelete(String module) {
        return SecurityUtils.canDelete(module);
    }

    /**
     * Verifica si el usuario actual puede eliminar registros
     */
    public boolean canDelete() {
        return SecurityUtils.canDelete();
    }

    /**
     * Verifica si el usuario actual puede leer registros para un módulo específico
     */
    public boolean canRead(String module) {
        return SecurityUtils.canRead(module);
    }

    /**
     * Verifica si el usuario actual puede leer registros
     */
    public boolean canRead() {
        return SecurityUtils.canRead();
    }

    /**
     * Verifica si el usuario actual es administrador
     */
    public boolean isAdmin() {
        return SecurityUtils.isAdmin();
    }

    /**
     * Verifica si el usuario actual es empleado
     */
    public boolean isEmpleado() {
        return SecurityUtils.isEmpleado();
    }

    /**
     * Verifica si el usuario tiene acceso completo
     */
    public boolean hasFullAccess() {
        return SecurityUtils.hasFullAccess();
    }

    /**
     * Verifica si el usuario tiene acceso limitado (solo lectura y creación)
     */
    public boolean hasLimitedAccess() {
        return SecurityUtils.hasLimitedAccess();
    }

    /**
     * Obtiene el rol del usuario actual
     */
    public String getCurrentUserRole() {
        return SecurityUtils.getCurrentUserRole();
    }

    /**
     * Obtiene el nombre del usuario actual
     */
    public String getCurrentUsername() {
        return SecurityUtils.getCurrentUsername();
    }

    /**
     * Verifica si el usuario tiene un rol específico
     */
    public boolean hasRole(String role) {
        return SecurityUtils.hasRole(role);
    }

    /**
     * Mensaje de permisos para mostrar en la UI
     */
    public String getPermissionMessage() {
        if (isAdmin()) {
            return "Administrador - Acceso completo";
        } else if (isEmpleado()) {
            return "Empleado - Solo lectura y creación";
        } else {
            return "Usuario - Sin permisos especiales";
        }
    }
}

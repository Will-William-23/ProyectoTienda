package com.boutique.uniformes.security;

import com.boutique.uniformes.domain.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("securityUtils")
public class SecurityUtils {

    public static Usuario getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Usuario) {
            return (Usuario) authentication.getPrincipal();
        }
        return null;
    }

    public static String getCurrentUsername() {
        Usuario user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    public static Long getCurrentUserId() {
        Usuario user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    public static boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getAuthorities().stream()
                    .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
        }
        return false;
    }

    public static boolean hasAnyRole(String... roles) {
        for (String role : roles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isAdmin() {
        return hasRole("ADMINISTRADOR");
    }

    public static boolean isEmpleado() {
        return hasRole("EMPLEADO");
    }

    public static boolean isVendedor() {
        return hasRole("VENDEDOR");
    }

    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal());
    }

    // Métodos de permisos CRUD basados en roles
    public static boolean canCreate() {
        // ADMIN y EMPLEADO pueden crear
        return isAdmin() || isEmpleado();
    }

    public static boolean canCreate(String module) {
        // Por ahora todos los módulos tienen la misma lógica
        return canCreate();
    }

    public static boolean canEdit() {
        // Solo ADMIN puede editar
        return isAdmin();
    }

    public static boolean canEdit(String module) {
        // Por ahora todos los módulos tienen la misma lógica
        return canEdit();
    }

    public static boolean canDelete() {
        // Solo ADMIN puede eliminar
        return isAdmin();
    }

    public static boolean canDelete(String module) {
        // Por ahora todos los módulos tienen la misma lógica
        return canDelete();
    }

    public static boolean canRead() {
        // Todos los usuarios autenticados pueden leer
        return isAuthenticated();
    }

    public static boolean canRead(String module) {
        // Por ahora todos los módulos tienen la misma lógica
        return canRead();
    }

    public static boolean hasFullAccess() {
        // Solo ADMIN tiene acceso completo
        return isAdmin();
    }

    public static boolean hasLimitedAccess() {
        // EMPLEADO tiene acceso limitado (crear y leer, no editar/eliminar)
        return isEmpleado();
    }

    public static String getCurrentUserRole() {
        if (isAdmin()) {
            return "ADMINISTRADOR";
        } else if (isEmpleado()) {
            return "EMPLEADO";
        } else if (isVendedor()) {
            return "VENDEDOR";
        }
        return "USUARIO";
    }
}

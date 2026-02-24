package com.boutique.uniformes.util;

public class SecurityUtils {
    // Métodos sobrecargados para aceptar el nombre del módulo
    public static boolean canRead(String module) {
        return canRead();
    }
    public static boolean canCreate(String module) {
        return canCreate();
    }
    public static boolean canEdit(String module) {
        return canEdit();
    }
    public static boolean canDelete(String module) {
        return canDelete();
    }
    // Simulación de permisos, reemplaza con tu lógica real
    public static Long getCurrentUserId() {
        return 1L;
    }
    // Simulación de permisos, reemplaza con tu lógica real
    public static boolean canCreate() {
        // Aquí deberías validar el rol del usuario autenticado
        return true; // Cambia según tu lógica
    }
    public static boolean canEdit() {
        return true;
    }
    public static boolean canDelete() {
        return true;
    }
    public static boolean canRead() {
        return true;
    }
    public static boolean hasFullAccess() {
        return true;
    }
    public static boolean hasLimitedAccess() {
        return false;
    }
    public static String getCurrentUserRole() {
        return "ADMIN";
    }
    public static boolean isAdmin() {
        return true;
    }
    public static boolean isEmpleado() {
        return false;
    }
    public static String getCurrentUsername() {
        return "usuario_demo";
    }
    public static boolean hasRole(String role) {
        return "ADMIN".equals(role);
    }
}

package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.Uniforme;
import com.boutique.uniformes.security.SecurityUtils;
import com.boutique.uniformes.service.UniformeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class InventarioController {
    
    @Autowired
    private UniformeService uniformeService;
    
    @GetMapping("/inventario")
    public String mostrarStock(Model model, 
                              @RequestParam(required = false) String categoria,
                              @RequestParam(required = false) String busqueda,
                              @RequestParam(required = false) Boolean bajoStock,
                              RedirectAttributes redirectAttributes) {
        try {
            List<Uniforme> uniformes;
            
            // Aplicar filtros
            if (bajoStock != null && bajoStock) {
                uniformes = uniformeService.obtenerUniformesBajoStock();
            } else if (busqueda != null && !busqueda.trim().isEmpty()) {
                uniformes = uniformeService.busquedaInteligente(busqueda);
            } else if (categoria != null && !categoria.trim().isEmpty()) {
                // Para categoría usaremos filtro en memoria por ahora
                uniformes = uniformeService.obtenerUniformesActivos().stream()
                    .filter(u -> u.getCategoria() != null && u.getCategoria().toLowerCase().contains(categoria.toLowerCase()))
                    .toList();
            } else {
                uniformes = uniformeService.obtenerUniformesActivos();
            }
            
            // Obtener estadísticas
            long totalUniformes = uniformeService.contarUniformesActivos();
            long uniformesBajoStock = uniformeService.contarUniformesBajoStock();
            List<String> categorias = uniformeService.obtenerCategorias();
            
            model.addAttribute("uniformes", uniformes);
            model.addAttribute("totalUniformes", totalUniformes);
            model.addAttribute("uniformesBajoStock", uniformesBajoStock);
            model.addAttribute("categorias", categorias);
            model.addAttribute("filtroCategoria", categoria);
            model.addAttribute("filtroBusqueda", busqueda);
            model.addAttribute("filtroBajoStock", bajoStock);
            
            // Verificar permisos si hay usuario autenticado
            boolean puedeEditar = false;
            boolean puedeEliminar = false;
            boolean puedeCrear = false;
            
            try {
                puedeEditar = SecurityUtils.canEdit();
                puedeEliminar = SecurityUtils.canDelete();
                puedeCrear = SecurityUtils.canCreate();
            } catch (Exception e) {
                // Usuario no autenticado o sin permisos
                puedeEditar = false;
                puedeEliminar = false;
                puedeCrear = false;
            }
            
            model.addAttribute("puedeEditar", puedeEditar);
            model.addAttribute("puedeEliminar", puedeEliminar);
            model.addAttribute("puedeCrear", puedeCrear);
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar el inventario: " + e.getMessage());
            return "redirect:/dashboard";
        }
        
        return "inventario/stock";
    }

    @GetMapping("/inventario/stock")
    public String verStock(Model model, 
                          @RequestParam(required = false) String categoria,
                          @RequestParam(required = false) String busqueda,
                          @RequestParam(required = false) String estado,
                          @RequestParam(defaultValue = "nombre") String sortBy,
                          @RequestParam(defaultValue = "asc") String sortDir,
                          RedirectAttributes redirectAttributes) {
        try {
            List<Uniforme> uniformes;
            
            // Aplicar filtros
            if (busqueda != null && !busqueda.trim().isEmpty()) {
                uniformes = uniformeService.busquedaInteligente(busqueda);
            } else if (categoria != null && !categoria.trim().isEmpty()) {
                uniformes = uniformeService.obtenerUniformesActivos().stream()
                    .filter(u -> u.getCategoria() != null && u.getCategoria().toLowerCase().contains(categoria.toLowerCase()))
                    .toList();
            } else {
                uniformes = uniformeService.obtenerUniformesActivos();
            }
            
            // Filtrar por estado
            if (estado != null && !estado.trim().isEmpty()) {
                switch (estado) {
                    case "en-stock":
                        uniformes = uniformes.stream()
                            .filter(u -> u.getStockActual() > u.getStockMinimo())
                            .toList();
                        break;
                    case "bajo-stock":
                        uniformes = uniformes.stream()
                            .filter(u -> u.getStockActual() > 0 && u.getStockActual() <= u.getStockMinimo())
                            .toList();
                        break;
                    case "sin-stock":
                        uniformes = uniformes.stream()
                            .filter(u -> u.getStockActual() == 0)
                            .toList();
                        break;
                }
            }
            
            // Aplicar ordenamiento
            uniformes = uniformes.stream()
                .sorted((u1, u2) -> {
                    int comparison = 0;
                    switch (sortBy) {
                        case "codigo":
                            comparison = u1.getCodigo().compareToIgnoreCase(u2.getCodigo());
                            break;
                        case "stockActual":
                            comparison = Integer.compare(u1.getStockActual(), u2.getStockActual());
                            break;
                        case "precio":
                            comparison = u1.getPrecio().compareTo(u2.getPrecio());
                            break;
                        default: // nombre
                            comparison = u1.getNombre().compareToIgnoreCase(u2.getNombre());
                            break;
                    }
                    return "desc".equals(sortDir) ? -comparison : comparison;
                })
                .toList();
            
            // Calcular estadísticas
            List<Uniforme> todosUniformes = uniformeService.obtenerUniformesActivos();
            long totalUniformes = todosUniformes.size();
            long uniformesEnStock = todosUniformes.stream()
                .filter(u -> u.getStockActual() > u.getStockMinimo())
                .count();
            long uniformesBajoStock = todosUniformes.stream()
                .filter(u -> u.getStockActual() > 0 && u.getStockActual() <= u.getStockMinimo())
                .count();
            long uniformesSinStock = todosUniformes.stream()
                .filter(u -> u.getStockActual() == 0)
                .count();
            
            List<String> categorias = uniformeService.obtenerCategorias();
            
            // Agregar datos al modelo
            model.addAttribute("uniformes", uniformes);
            model.addAttribute("totalUniformes", totalUniformes);
            model.addAttribute("uniformesEnStock", uniformesEnStock);
            model.addAttribute("uniformesBajoStock", uniformesBajoStock);
            model.addAttribute("uniformesSinStock", uniformesSinStock);
            model.addAttribute("categorias", categorias);
            
            // Agregar filtros actuales
            model.addAttribute("filtroCategoria", categoria);
            model.addAttribute("filtroBusqueda", busqueda);
            model.addAttribute("filtroEstado", estado);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            
            // Verificar permisos
            boolean puedeEditar = false;
            boolean puedeEliminar = false;
            boolean puedeCrear = false;
            
            try {
                puedeEditar = SecurityUtils.canEdit();
                puedeEliminar = SecurityUtils.canDelete();
                puedeCrear = SecurityUtils.canCreate();
            } catch (Exception e) {
                // Usuario no autenticado o sin permisos
                puedeEditar = false;
                puedeEliminar = false;
                puedeCrear = false;
            }
            
            model.addAttribute("puedeEditar", puedeEditar);
            model.addAttribute("puedeEliminar", puedeEliminar);
            model.addAttribute("puedeCrear", puedeCrear);
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cargar el inventario: " + e.getMessage());
            return "redirect:/dashboard";
        }
        
        return "inventario/stock";
    }

    @PostMapping("/inventario/actualizar-stock")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> actualizarStock(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(payload.get("id").toString());
            Integer nuevoStock = Integer.valueOf(payload.get("stock").toString());
            uniformeService.actualizarStock(id, nuevoStock);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

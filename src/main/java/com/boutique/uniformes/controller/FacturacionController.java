package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.Cliente;
import com.boutique.uniformes.domain.Empleado;
import com.boutique.uniformes.domain.Uniforme;
import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.service.ClienteService;
import com.boutique.uniformes.service.EmpleadoService;
import com.boutique.uniformes.service.UniformeService;
import com.boutique.uniformes.service.VentaService;
import com.boutique.uniformes.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/facturacion")
@RequiredArgsConstructor
public class FacturacionController {

    private final VentaService ventaService;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final UniformeService uniformeService;

    // Página principal de facturación (unificada)
    @GetMapping
    public String facturacion(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(defaultValue = "fechaVenta") String sortBy,
                             @RequestParam(defaultValue = "desc") String sortDir,
                             @RequestParam(required = false) String buscar,
                             @RequestParam(required = false) LocalDate fechaInicio,
                             @RequestParam(required = false) LocalDate fechaFin,
                             Model model) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Venta> facturas;
        
        if (buscar != null && !buscar.trim().isEmpty()) {
            facturas = ventaService.buscarVentas(buscar.trim(), pageable);
        } else if (fechaInicio != null && fechaFin != null) {
            facturas = ventaService.obtenerVentasEntreFechas(fechaInicio, fechaFin, pageable);
        } else {
            facturas = ventaService.obtenerVentasPaginadas(pageable);
        }
        
        model.addAttribute("facturas", facturas);
        model.addAttribute("buscar", buscar);
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("puedeCrear", SecurityUtils.canCreate());
        model.addAttribute("puedeEditar", SecurityUtils.canEdit());
        model.addAttribute("puedeEliminar", SecurityUtils.canDelete());
        
        return "facturacion/index";
    }

    // API para guardar nueva factura
    @PostMapping("/api/guardar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> guardarFactura(@RequestBody Venta venta) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos
            if (!SecurityUtils.canCreate()) {
                response.put("success", false);
                response.put("message", "No tiene permisos para crear facturas");
                return ResponseEntity.status(403).body(response);
            }
            
            // Obtener empleado actual como vendedor
            List<Empleado> empleados = empleadoService.obtenerEmpleadosActivos();
            if (!empleados.isEmpty()) {
                venta.setVendedor(empleados.get(0));
            }
            
            Venta ventaGuardada = ventaService.procesarVenta(venta);
            
            response.put("success", true);
            response.put("message", "Factura guardada exitosamente");
            response.put("numeroFactura", ventaGuardada.getNumeroFactura());
            response.put("id", ventaGuardada.getId());
            response.put("venta", ventaGuardada);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al guardar la factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para actualizar factura existente
    @PutMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> actualizarFactura(@PathVariable Long id, @RequestBody Venta venta) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos
            if (!SecurityUtils.canEdit()) {
                response.put("success", false);
                response.put("message", "No tiene permisos para editar facturas");
                return ResponseEntity.status(403).body(response);
            }
            
            venta.setId(id);
            Venta ventaActualizada = ventaService.actualizarVenta(venta);
            
            response.put("success", true);
            response.put("message", "Factura actualizada exitosamente");
            response.put("numeroFactura", ventaActualizada.getNumeroFactura());
            response.put("id", ventaActualizada.getId());
            response.put("venta", ventaActualizada);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al actualizar la factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para eliminar factura
    @DeleteMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> eliminarFactura(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar permisos
            if (!SecurityUtils.canDelete()) {
                response.put("success", false);
                response.put("message", "No tiene permisos para eliminar facturas");
                return ResponseEntity.status(403).body(response);
            }
            
            ventaService.eliminarVenta(id);
            
            response.put("success", true);
            response.put("message", "Factura eliminada exitosamente");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al eliminar la factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para obtener factura por ID
    @GetMapping("/api/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerFactura(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Venta venta = ventaService.obtenerVentaPorId(id);
            
            response.put("success", true);
            response.put("venta", venta);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al obtener la factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para búsqueda inteligente de clientes
    @GetMapping("/api/buscar-cliente")
    @ResponseBody
    public ResponseEntity<List<Cliente>> buscarClientes(@RequestParam String query) {
        try {
            List<Cliente> clientes = clienteService.buscarClientesInteligente(query);
            return ResponseEntity.ok(clientes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para búsqueda inteligente de productos
    @GetMapping("/api/buscar-producto")
    @ResponseBody
    public ResponseEntity<List<Uniforme>> buscarProductos(@RequestParam String query) {
        try {
            List<Uniforme> uniformes = uniformeService.busquedaInteligente(query);
            return ResponseEntity.ok(uniformes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para obtener productos similares
    @GetMapping("/api/productos-similares")
    @ResponseBody
    public ResponseEntity<List<Uniforme>> obtenerProductosSimilares(@RequestParam String nombre) {
        try {
            List<Uniforme> productosSimilares = uniformeService.busquedaInteligente(nombre);
            return ResponseEntity.ok(productosSimilares);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para validar stock
    @GetMapping("/api/validar-stock/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> validarStock(@PathVariable Long id, @RequestParam Integer cantidad) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Uniforme uniforme = uniformeService.obtenerUniformePorId(id);
            boolean stockDisponible = uniforme.getStockActual() >= cantidad;
            
            response.put("success", true);
            response.put("stockDisponible", stockDisponible);
            response.put("stockActual", uniforme.getStockActual());
            response.put("stockMinimo", uniforme.getStockMinimo());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al validar stock: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}

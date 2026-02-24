package com.boutique.uniformes.controller;

import com.boutique.uniformes.domain.Empleado;
import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.DetalleVenta;
import com.boutique.uniformes.dto.VentaRequestDTO;
import com.boutique.uniformes.service.ClienteService;
import com.boutique.uniformes.service.EmpleadoService;
import com.boutique.uniformes.service.UniformeService;
import com.boutique.uniformes.service.VentaService;
import com.boutique.uniformes.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;

@Controller
@RequestMapping("/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final ClienteService clienteService;
    private final EmpleadoService empleadoService;
    private final UniformeService uniformeService;

    // Dashboard principal
    @GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {
        // Total de clientes activos
        long totalClientes = 0;
        try {
            totalClientes = clienteService.obtenerClientesActivos().size();
        } catch (Exception e) {}

        // Total de empleados activos
        long totalEmpleados = 0;
        try {
            Long empleados = empleadoService.contarEmpleadosActivos();
            totalEmpleados = empleados != null ? empleados : 0;
        } catch (Exception e) {}

        // Total de productos (uniformes) activos
        long totalProductos = 0;
        try {
            Long productos = uniformeService.contarUniformesActivos();
            totalProductos = productos != null ? productos : 0;
        } catch (Exception e) {}

        // Ventas de hoy
        long ventasHoy = 0;
        try {
            LocalDate hoy = LocalDate.now();
            Long ventas = ventaService.contarVentasEntreFechas(hoy, hoy);
            ventasHoy = ventas != null ? ventas : 0;
        } catch (Exception e) {}

        model.addAttribute("totalClientes", totalClientes);
        model.addAttribute("totalEmpleados", totalEmpleados);
        model.addAttribute("totalProductos", totalProductos);
        model.addAttribute("ventasHoy", ventasHoy);
        return "dashboard";
    }

    @GetMapping
    public String listarVentas(@RequestParam(defaultValue = "0") int page,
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
        Page<Venta> ventas;
        
        if (fechaInicio != null && fechaFin != null) {
            ventas = ventaService.obtenerVentasEntreFechas(fechaInicio, fechaFin, pageable);
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);
        } else if (buscar != null && !buscar.trim().isEmpty()) {
            ventas = ventaService.buscarVentas(buscar, pageable);
            model.addAttribute("buscar", buscar);
        } else {
            ventas = ventaService.obtenerVentasPaginadas(pageable);
        }
        
        model.addAttribute("ventas", ventas);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        
        return "ventas/lista";
    }

    @GetMapping("/nueva")
    public String mostrarFormularioNueva(Model model, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.canCreate()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear ventas");
            return "redirect:/ventas";
        }
        
        Venta venta = new Venta();
        venta.setDetalles(new ArrayList<>());
        
        model.addAttribute("venta", venta);
        model.addAttribute("clientes", clienteService.obtenerClientesActivos());
        model.addAttribute("empleados", empleadoService.obtenerEmpleadosActivos());
        model.addAttribute("uniformes", uniformeService.obtenerUniformesDisponibles());
        model.addAttribute("titulo", "Nueva Venta");
        
        return "ventas/factura";
    }

    @GetMapping("/factura")
    public String mostrarFacturaNueva(Model model, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.canCreate()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear ventas");
            return "redirect:/ventas";
        }
        
        // Agregar datos necesarios para la facturación
        model.addAttribute("clientes", clienteService.obtenerClientesActivos());
        model.addAttribute("empleados", empleadoService.obtenerEmpleadosActivos());
        model.addAttribute("uniformes", uniformeService.obtenerUniformesDisponibles());
        
        return "ventas/factura-nueva";
    }

    @GetMapping("/facturacion")
    public String mostrarSistemaFacturacion(Model model, RedirectAttributes redirectAttributes) {
        if (!SecurityUtils.canCreate()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear ventas");
            return "redirect:/ventas";
        }
        
        // Agregar datos necesarios para la facturación
        model.addAttribute("clientes", clienteService.obtenerClientesActivos());
        model.addAttribute("empleados", empleadoService.obtenerEmpleadosActivos());
        model.addAttribute("uniformes", uniformeService.obtenerUniformesDisponibles());
        
        return "ventas/factura-nueva";
    }

    @PostMapping("/guardar")
    public String guardarVenta(@Valid @ModelAttribute("venta") Venta venta,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (!SecurityUtils.canCreate()) {
            redirectAttributes.addFlashAttribute("error", "No tiene permisos para crear ventas");
            return "redirect:/ventas";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("clientes", clienteService.obtenerClientesActivos());
            model.addAttribute("empleados", empleadoService.obtenerEmpleadosActivos());
            model.addAttribute("uniformes", uniformeService.obtenerUniformesDisponibles());
            model.addAttribute("titulo", "Nueva Venta");
            return "ventas/factura";
        }

        try {
            Venta ventaGuardada = ventaService.procesarVenta(venta);
            redirectAttributes.addFlashAttribute("success", 
                "Venta procesada exitosamente. Factura: " + ventaGuardada.getNumeroFactura());
            return "redirect:/ventas/ver/" + ventaGuardada.getId();
        } catch (Exception e) {
            model.addAttribute("error", "Error al procesar venta: " + e.getMessage());
            model.addAttribute("clientes", clienteService.obtenerClientesActivos());
            model.addAttribute("empleados", empleadoService.obtenerEmpleadosActivos());
            model.addAttribute("uniformes", uniformeService.obtenerUniformesDisponibles());
            model.addAttribute("titulo", "Nueva Venta");
            return "ventas/factura";
        }
    }

    @GetMapping("/ver/{id}")
    public String verVenta(@PathVariable Long id, Model model) {
        Venta venta = ventaService.obtenerVentaPorId(id);
        model.addAttribute("venta", venta);
        return "ventas/detalle";
    }

    @GetMapping("/factura/{id}")
    public String imprimirFactura(@PathVariable Long id, Model model) {
        Venta venta = ventaService.obtenerVentaPorId(id);
        model.addAttribute("venta", venta);
        return "ventas/factura";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelarVenta(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ventaService.cancelarVenta(id);
            redirectAttributes.addFlashAttribute("success", "Venta cancelada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cancelar venta: " + e.getMessage());
        }
        return "redirect:/ventas";
    }
    


// API para guardar nueva factura
@PostMapping("/api/ventas/guardar")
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
        
        Venta ventaGuardada = ventaService.guardarVenta(venta);
        
        response.put("success", true);
        response.put("message", "Factura guardada exitosamente");
        response.put("numeroFactura", ventaGuardada.getNumeroFactura());
        response.put("id", ventaGuardada.getId());
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        response.put("success", false);
        response.put("message", "Error al guardar la factura: " + e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}

// API para actualizar factura existente
@PutMapping("/api/ventas/{id}")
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
        
        return ResponseEntity.ok(response);
    } catch (Exception e) {
        response.put("success", false);
        response.put("message", "Error al actualizar la factura: " + e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
}

// API para eliminar factura
@DeleteMapping("/api/ventas/{id}")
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
}    // API para obtener factura por ID
    @GetMapping("/api/ventas/{id}")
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

    // API para obtener lista de facturas en formato JSON
    @GetMapping("/api/ventas")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerFacturasJson(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fechaVenta") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String buscar) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Venta> ventas;
            
            if (buscar != null && !buscar.trim().isEmpty()) {
                ventas = ventaService.buscarVentas(buscar, pageable);
            } else {
                ventas = ventaService.obtenerVentasPaginadas(pageable);
            }
            
            response.put("success", true);
            response.put("ventas", ventas.getContent());
            response.put("totalPages", ventas.getTotalPages());
            response.put("totalElements", ventas.getTotalElements());
            response.put("currentPage", ventas.getNumber());
            response.put("pageSize", ventas.getSize());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al obtener las facturas: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para búsqueda inteligente de clientes
    @GetMapping("/api/buscar-cliente")
    @ResponseBody
    public ResponseEntity<List<com.boutique.uniformes.domain.Cliente>> buscarClientePorCedulaONombre(@RequestParam String query) {
        try {
            List<com.boutique.uniformes.domain.Cliente> clientes = clienteService.buscarClientesInteligente(query);
            return ResponseEntity.ok(clientes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para buscar cliente específico por documento (cédula)
    @GetMapping("/api/buscar-cliente-por-documento")
    @ResponseBody
    public ResponseEntity<com.boutique.uniformes.domain.Cliente> buscarClientePorDocumento(@RequestParam String documento) {
        try {
            com.boutique.uniformes.domain.Cliente cliente = clienteService.buscarPorDocumento(documento);
            return ResponseEntity.ok(cliente);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // API para búsqueda inteligente de productos
    @GetMapping("/api/buscar-producto")
    @ResponseBody
    public ResponseEntity<List<com.boutique.uniformes.domain.Uniforme>> buscarProductoPorCodigoONombre(@RequestParam String query) {
        try {
            System.out.println("=== DEBUG BÚSQUEDA PRODUCTOS ===");
            System.out.println("Query recibida: '" + query + "'");
            System.out.println("Longitud query: " + query.length());
            
            // Verificar que el servicio esté disponible
            if (uniformeService == null) {
                System.out.println("ERROR: uniformeService es null");
                return ResponseEntity.badRequest().body(new ArrayList<>());
            }
            
            // MÉTODO SIMPLE: Buscar TODOS los productos disponibles si no encuentra nada
            List<com.boutique.uniformes.domain.Uniforme> uniformes;
            
            try {
                uniformes = uniformeService.busquedaInteligente(query);
                System.out.println("Productos encontrados con búsqueda inteligente: " + uniformes.size());
            } catch (Exception e) {
                System.out.println("Error en búsqueda inteligente: " + e.getMessage());
                uniformes = new ArrayList<>();
            }
            
            // Si no encuentra nada, devolver todos los productos disponibles
            if (uniformes.isEmpty()) {
                System.out.println("No se encontraron productos, obteniendo todos los disponibles...");
                try {
                    List<com.boutique.uniformes.domain.Uniforme> todosLosProductos = uniformeService.obtenerUniformesDisponibles();
                    System.out.println("Total productos disponibles en BD: " + todosLosProductos.size());
                    
                    if (!todosLosProductos.isEmpty()) {
                        System.out.println("Devolviendo los primeros 10 productos como fallback");
                        uniformes = todosLosProductos.stream().limit(10).toList();
                    }
                } catch (Exception ex) {
                    System.out.println("Error obteniendo productos para debug: " + ex.getMessage());
                }
            }
            
            if (!uniformes.isEmpty()) {
                for (com.boutique.uniformes.domain.Uniforme u : uniformes) {
                    System.out.println("- Producto: ID=" + u.getId() + 
                                     ", Nombre='" + u.getNombre() + 
                                     "', Código='" + u.getCodigo() + 
                                     "', Stock=" + u.getStockActual() +
                                     ", Activo=" + u.getActivo());
                }
            } else {
                System.out.println("CRÍTICO: No hay productos en la base de datos");
            }
            
            System.out.println("=== FIN DEBUG BÚSQUEDA ===");
            return ResponseEntity.ok(uniformes);
            
        } catch (Exception e) {
            System.out.println("ERROR CRÍTICO en búsqueda: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para verificar datos de productos (debug)
    @GetMapping("/api/debug/productos")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> debugProductos() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<com.boutique.uniformes.domain.Uniforme> todosLosProductos = uniformeService.obtenerUniformesDisponibles();
            
            response.put("totalProductos", todosLosProductos.size());
            response.put("productos", todosLosProductos.stream().limit(5).map(u -> {
                Map<String, Object> prod = new HashMap<>();
                prod.put("id", u.getId());
                prod.put("codigo", u.getCodigo());
                prod.put("nombre", u.getNombre());
                prod.put("categoria", u.getCategoria());
                prod.put("stock", u.getStockActual());
                prod.put("activo", u.getActivo());
                return prod;
            }).toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para probar búsqueda directa
    @GetMapping("/api/test/buscar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testBusqueda(@RequestParam String query) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Test 1: Todos los productos
            List<com.boutique.uniformes.domain.Uniforme> todos = uniformeService.obtenerUniformesDisponibles();
            response.put("totalProductos", todos.size());
            
            // Test 2: Búsqueda inteligente
            List<com.boutique.uniformes.domain.Uniforme> encontrados = uniformeService.busquedaInteligente(query);
            response.put("productosEncontrados", encontrados.size());
            response.put("productos", encontrados.stream().map(u -> {
                Map<String, Object> prod = new HashMap<>();
                prod.put("id", u.getId());
                prod.put("codigo", u.getCodigo());
                prod.put("nombre", u.getNombre());
                prod.put("categoria", u.getCategoria());
                return prod;
            }).toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API SIMPLE para obtener todos los productos (FALLBACK)
    @GetMapping("/api/productos-simple")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> obtenerProductosSimple() {
        try {
            System.out.println("=== API SIMPLE - OBTENIENDO PRODUCTOS ===");
            List<com.boutique.uniformes.domain.Uniforme> productos = uniformeService.obtenerUniformesDisponibles();
            System.out.println("Productos encontrados: " + productos.size());
            
            List<Map<String, Object>> result = productos.stream()
                .limit(20) // Limitar a 20 productos
                .map(u -> {
                    Map<String, Object> prod = new HashMap<>();
                    prod.put("id", u.getId());
                    prod.put("codigo", u.getCodigo());
                    prod.put("nombre", u.getNombre());
                    prod.put("precio", u.getPrecio());
                    prod.put("stockActual", u.getStockActual());
                    prod.put("descripcion", u.getDescripcion());
                    prod.put("categoria", u.getCategoria());
                    return prod;
                })
                .toList();
                
            System.out.println("=== FIN API SIMPLE ===");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.out.println("ERROR en API simple: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

    // API para verificar empleados disponibles
    @GetMapping("/api/debug/empleados")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> debugEmpleados() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<com.boutique.uniformes.domain.Empleado> empleados = empleadoService.obtenerEmpleadosActivos();
            String currentUser = SecurityUtils.getCurrentUsername();
            
            response.put("totalEmpleados", empleados.size());
            response.put("usuarioActual", currentUser);
            response.put("empleados", empleados.stream().limit(3).map(e -> {
                Map<String, Object> emp = new HashMap<>();
                emp.put("id", e.getId());
                emp.put("nombre", e.getNombre());
                emp.put("documento", e.getDocumento());
                emp.put("activo", e.getActivo());
                return emp;
            }).toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para guardar una nueva venta/factura
    @PostMapping("/api/guardar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> guardarFactura(@RequestBody VentaRequestDTO ventaRequestDTO) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validar datos de entrada
            if (ventaRequestDTO.getClienteId() == null) {
                response.put("success", false);
                response.put("message", "Debe seleccionar un cliente");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (ventaRequestDTO.getDetalles() == null || ventaRequestDTO.getDetalles().isEmpty()) {
                response.put("success", false);
                response.put("message", "Debe agregar al menos un producto a la factura");
                return ResponseEntity.badRequest().body(response);
            }
            
            // Convertir DTO a entidad
            Venta venta = convertirDTOAVenta(ventaRequestDTO);
            
            // Procesar y guardar la venta
            Venta ventaGuardada = ventaService.procesarVenta(venta);
            
            response.put("success", true);
            response.put("message", "Factura guardada exitosamente");
            response.put("numeroFactura", ventaGuardada.getNumeroFactura());
            response.put("ventaId", ventaGuardada.getId());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al guardar la factura: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // API para obtener información de un producto por ID
    @GetMapping("/api/producto/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerProductoPorId(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            com.boutique.uniformes.domain.Uniforme uniforme = uniformeService.obtenerUniformePorId(id);
            
            Map<String, Object> productoInfo = new HashMap<>();
            productoInfo.put("id", uniforme.getId());
            productoInfo.put("codigo", uniforme.getCodigo());
            productoInfo.put("nombre", uniforme.getNombre());
            productoInfo.put("descripcion", uniforme.getDescripcion());
            productoInfo.put("precio", uniforme.getPrecio());
            productoInfo.put("stockActual", uniforme.getStockActual());
            
            response.put("success", true);
            response.put("producto", productoInfo);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Producto no encontrado");
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Método auxiliar para convertir DTO a entidad
    private Venta convertirDTOAVenta(VentaRequestDTO dto) {
        Venta venta = new Venta();
        
        // Datos básicos
        venta.setId(dto.getId());
        venta.setNumeroFactura(dto.getNumeroFactura());
        venta.setFechaVenta(dto.getFechaVenta() != null ? dto.getFechaVenta() : LocalDateTime.now());
        venta.setSubtotal(dto.getSubtotal() != null ? dto.getSubtotal() : BigDecimal.ZERO);
        venta.setDescuento(dto.getDescuento() != null ? dto.getDescuento() : BigDecimal.ZERO);
        venta.setImpuesto(dto.getImpuesto() != null ? dto.getImpuesto() : BigDecimal.ZERO);
        venta.setTotal(dto.getTotal() != null ? dto.getTotal() : BigDecimal.ZERO);
        
        // Estado
        if (dto.getEstado() != null) {
            venta.setEstado(Venta.EstadoVenta.valueOf(dto.getEstado()));
        } else {
            venta.setEstado(Venta.EstadoVenta.COMPLETADA);
        }
        
        // Cliente
        if (dto.getClienteId() != null) {
            try {
                venta.setCliente(clienteService.obtenerClientePorId(dto.getClienteId()));
            } catch (Exception e) {
                throw new RuntimeException("Cliente no encontrado con ID: " + dto.getClienteId());
            }
        }
        
        // Vendedor (usuario actual)
        try {
            System.out.println("DEBUG: Obteniendo vendedor...");
            String username = SecurityUtils.getCurrentUsername();
            System.out.println("DEBUG: Username actual: " + username);
            
            if (username != null) {
                try {
                    // Buscar empleado por documento
                    com.boutique.uniformes.domain.Empleado vendedor = empleadoService.obtenerEmpleadoPorDocumento(username);
                    venta.setVendedor(vendedor);
                    System.out.println("DEBUG: Vendedor encontrado por documento: " + vendedor.getNombre());
                } catch (Exception e) {
                    System.out.println("DEBUG: No se encontró empleado por documento, buscando empleados activos...");
                    // Si no se encuentra por documento, usar el primer empleado activo
                    List<com.boutique.uniformes.domain.Empleado> empleados = empleadoService.obtenerEmpleadosActivos();
                    if (!empleados.isEmpty()) {
                        venta.setVendedor(empleados.get(0));
                        System.out.println("DEBUG: Usando primer empleado activo: " + empleados.get(0).getNombre());
                    } else {
                        throw new RuntimeException("No hay empleados activos disponibles");
                    }
                }
            } else if (dto.getVendedorId() != null) {
                venta.setVendedor(empleadoService.obtenerEmpleadoPorId(dto.getVendedorId()));
                System.out.println("DEBUG: Vendedor asignado por ID del DTO");
            } else {
                // Fallback final: usar el primer empleado activo
                System.out.println("DEBUG: Fallback - obteniendo primer empleado activo...");
                List<com.boutique.uniformes.domain.Empleado> empleados = empleadoService.obtenerEmpleadosActivos();
                if (!empleados.isEmpty()) {
                    venta.setVendedor(empleados.get(0));
                    System.out.println("DEBUG: Fallback exitoso - vendedor: " + empleados.get(0).getNombre());
                } else {
                    throw new RuntimeException("No hay empleados activos disponibles para asignar como vendedor");
                }
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error obteniendo vendedor: " + e.getMessage());
            // Último fallback: crear un vendedor temporal o usar admin
            try {
                List<com.boutique.uniformes.domain.Empleado> empleados = empleadoService.obtenerEmpleadosActivos();
                if (!empleados.isEmpty()) {
                    venta.setVendedor(empleados.get(0));
                    System.out.println("DEBUG: Último fallback exitoso");
                } else {
                    throw new RuntimeException("CRÍTICO: No hay empleados en el sistema. Debe crear al menos un empleado activo.");
                }
            } catch (Exception ex) {
                throw new RuntimeException("Error crítico: No se puede asignar vendedor - " + ex.getMessage());
            }
        }
        
        // Detalles
        List<DetalleVenta> detalles = new ArrayList<>();
        if (dto.getDetalles() != null) {
            for (VentaRequestDTO.DetalleVentaRequestDTO detalleDto : dto.getDetalles()) {
                DetalleVenta detalle = new DetalleVenta();
                detalle.setId(detalleDto.getId());
                detalle.setCantidad(detalleDto.getCantidad());
                detalle.setPrecioUnitario(detalleDto.getPrecioUnitario());
                detalle.setSubtotal(detalleDto.getSubtotal());
                detalle.setVenta(venta);
                
                // Obtener uniforme
                if (detalleDto.getUniformeId() != null) {
                    try {
                        detalle.setUniforme(uniformeService.obtenerUniformePorId(detalleDto.getUniformeId()));
                    } catch (Exception e) {
                        throw new RuntimeException("Producto no encontrado con ID: " + detalleDto.getUniformeId());
                    }
                }
                
                detalles.add(detalle);
            }
        }
        venta.setDetalles(detalles);
        
        return venta;
    }
}

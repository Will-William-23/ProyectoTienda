/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Uniforme;
import com.boutique.uniformes.repository.UniformeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class UniformeServiceImpl implements UniformeService {

    private final UniformeRepository uniformeRepository;

    @Override
    public Uniforme guardarUniforme(Uniforme uniforme) {
        if (uniforme.getId() == null) {
            if (existeUniformePorCodigo(uniforme.getCodigo())) {
                throw new RuntimeException("Ya existe un uniforme con ese código");
            }
            uniforme.setFechaRegistro(LocalDateTime.now());
            uniforme.setActivo(true);
        }
        return uniformeRepository.save(uniforme);
    }

    @Override
    @Transactional(readOnly = true)
    public Uniforme obtenerUniformePorId(Long id) {
        return uniformeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Uniforme no encontrado con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Uniforme obtenerUniformePorCodigo(String codigo) {
        return uniformeRepository.findByCodigo(codigo)
                .orElseThrow(() -> new RuntimeException("Uniforme no encontrado con código: " + codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Uniforme> obtenerUniformesActivos() {
        return uniformeRepository.findByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Uniforme> obtenerUniformesDisponibles() {
        return uniformeRepository.findByActivoTrueAndStockActualGreaterThan(0);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Uniforme> obtenerUniformesPaginados(Pageable pageable) {
        return uniformeRepository.findByActivoTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Uniforme> buscarUniformes(String buscar, Pageable pageable) {
        return uniformeRepository.findByActivoTrueAndBusqueda(buscar, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Uniforme> obtenerUniformesPorCategoria(String categoria, Pageable pageable) {
        return uniformeRepository.findByActivoTrueAndCategoriaContainingIgnoreCase(categoria, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Uniforme> obtenerUniformesBajoStock(Pageable pageable) {
        return uniformeRepository.findByStockActualLessThanEqualStockMinimo(pageable);
    }

    @Override
    public void eliminarUniforme(Long id) {
        Uniforme uniforme = obtenerUniformePorId(id);
        uniforme.setActivo(false);
        uniformeRepository.save(uniforme);
    }

    @Override
    public void actualizarStock(Long id, Integer nuevoStock) {
        Uniforme uniforme = obtenerUniformePorId(id);
        uniforme.setStockActual(nuevoStock);
        uniformeRepository.save(uniforme);
    }

    @Override
    public void reducirStock(Long id, Integer cantidad) {
        Uniforme uniforme = obtenerUniformePorId(id);
        if (uniforme.getStockActual() < cantidad) {
            throw new RuntimeException("Stock insuficiente para el uniforme: " + uniforme.getNombre());
        }
        uniforme.setStockActual(uniforme.getStockActual() - cantidad);
        uniformeRepository.save(uniforme);
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarUniformesActivos() {
        return uniformeRepository.countByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarUniformesBajoStock() {
        return uniformeRepository.countByStockActualLessThanEqualStockMinimo();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> obtenerCategorias() {
        return uniformeRepository.findDistinctCategorias();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerUniformesMasVendidos(int limite) {
        Pageable pageable = PageRequest.of(0, limite);
        return uniformeRepository.findUniformesMasVendidos(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeUniformePorCodigo(String codigo) {
        return uniformeRepository.existsByCodigo(codigo);
    }

    @Override
    public List<Uniforme> busquedaInteligente(String query) {
        return busquedaMultipleEstrategia(query);
    }
    
    /**
     * Búsqueda múltiple con diferentes estrategias como fallback
     */
    private List<Uniforme> busquedaMultipleEstrategia(String query) {
        System.out.println("DEBUG: Iniciando búsqueda múltiple para: " + query);
        
        // Estrategia 1: Búsqueda exacta por código
        List<Uniforme> resultados = busquedaPorCodigoExacto(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por código exacto");
            return resultados;
        }
        
        // Estrategia 2: Búsqueda por TODOS los productos y filtrar en memoria
        resultados = busquedaEnMemoria(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por búsqueda en memoria");
            return resultados;
        }
        
        // Estrategia 3: Búsqueda inteligente original (repositorio)
        try {
            resultados = uniformeRepository.busquedaInteligente(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por búsqueda inteligente");
                return resultados;
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error en búsqueda inteligente: " + e.getMessage());
        }
        
        // Estrategia 4: Búsqueda por similitud de nombre
        resultados = busquedaPorNombreSimilitud(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por similitud de nombre");
            return resultados;
        }
        
        // Estrategia 5: Búsqueda por palabras clave individuales
        resultados = busquedaPorPalabrasClave(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por palabras clave");
            return resultados;
        }
        
        // Estrategia 6: Búsqueda parcial flexible
        resultados = busquedaParcialFlexible(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por búsqueda parcial");
            return resultados;
        }
        
        // Estrategia 7: Búsqueda súper flexible (coincidencia mínima)
        resultados = busquedaSuperFlexible(query);
        if (!resultados.isEmpty()) {
            System.out.println("DEBUG: Encontrados " + resultados.size() + " productos por búsqueda súper flexible");
            return resultados;
        }
        
        // Estrategia 8: Fallback final - mostrar algunos productos si existe el query
        if (query != null && !query.trim().isEmpty()) {
            resultados = fallbackFinal(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Fallback final devolvió " + resultados.size() + " productos");
                return resultados;
            }
        }
        
        System.out.println("DEBUG: No se encontraron productos con ninguna estrategia");
        return resultados; // Lista vacía
    }
    
    private List<Uniforme> busquedaPorCodigoExacto(String query) {
        try {
            return uniformeRepository.findByCodigoAndActivoTrue(query);
        } catch (Exception e) {
            System.out.println("DEBUG: Error búsqueda por código: " + e.getMessage());
            return List.of();
        }
    }
    
    private List<Uniforme> busquedaPorNombreSimilitud(String query) {
        try {
            // Estrategia 1: Búsqueda global flexible
            List<Uniforme> resultados = uniformeRepository.busquedaGlobalFlexible(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados con búsqueda global flexible: " + resultados.size());
                return resultados;
            }
            
            // Estrategia 2: Búsqueda exacta por nombre
            resultados = uniformeRepository.findByNombreExactoIgnoreCaseAndActivoTrue(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados con nombre exacto: " + resultados.size());
                return resultados;
            }
            
            // Estrategia 3: Búsqueda por contenido en nombre
            resultados = uniformeRepository.findByNombreContainingIgnoreCaseAndActivoTrue(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados con contenido en nombre: " + resultados.size());
                return resultados;
            }
            
            // Estrategia 4: Búsqueda con LIKE en query personalizada
            resultados = uniformeRepository.findByNombreLikeIgnoreCaseAndActivoTrue(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados con LIKE personalizado: " + resultados.size());
                return resultados;
            }
            
            // Estrategia 5: Búsqueda en nombre o descripción
            resultados = uniformeRepository.findByNombreOrDescripcionContainingIgnoreCaseAndActivoTrue(query);
            if (!resultados.isEmpty()) {
                System.out.println("DEBUG: Encontrados en nombre o descripción: " + resultados.size());
                return resultados;
            }
            
            // Estrategia 6: Normalizar query (quitar acentos y convertir a minúsculas)
            String queryNormalizado = normalizarTexto(query);
            if (!queryNormalizado.equals(query.toLowerCase())) {
                resultados = uniformeRepository.findByNombreContainingIgnoreCaseAndActivoTrue(queryNormalizado);
                if (!resultados.isEmpty()) {
                    System.out.println("DEBUG: Encontrados con query normalizado: " + resultados.size());
                    return resultados;
                }
            }
            
            return resultados;
        } catch (Exception e) {
            System.out.println("DEBUG: Error búsqueda por similitud: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    private List<Uniforme> busquedaPorPalabrasClave(String query) {
        try {
            String[] palabras = query.trim().split("\\s+");
            List<Uniforme> resultados = obtenerUniformesDisponibles();
            
            return resultados.stream()
                .filter(u -> {
                    String nombreCompleto = (u.getNombre() + " " + u.getDescripcion() + " " + u.getCategoria()).toLowerCase();
                    for (String palabra : palabras) {
                        if (nombreCompleto.contains(palabra.toLowerCase())) {
                            return true;
                        }
                    }
                    return false;
                })
                .toList();
        } catch (Exception e) {
            System.out.println("DEBUG: Error búsqueda por palabras clave: " + e.getMessage());
            return List.of();
        }
    }
    
    private List<Uniforme> busquedaParcialFlexible(String query) {
        try {
            List<Uniforme> todosLosUniformes = obtenerUniformesDisponibles();
            String queryLimpio = query.toLowerCase().trim();
            
            return todosLosUniformes.stream()
                .filter(u -> {
                    String nombre = u.getNombre().toLowerCase();
                    String categoria = u.getCategoria() != null ? u.getCategoria().toLowerCase() : "";
                    String descripcion = u.getDescripcion() != null ? u.getDescripcion().toLowerCase() : "";
                    
                    // Búsqueda muy flexible
                    return nombre.contains(queryLimpio) || 
                           categoria.contains(queryLimpio) ||
                           descripcion.contains(queryLimpio) ||
                           queryLimpio.contains(nombre.substring(0, Math.min(3, nombre.length())));
                })
                .toList();
        } catch (Exception e) {
            System.out.println("DEBUG: Error búsqueda parcial flexible: " + e.getMessage());
            return List.of();
        }
    }
    
    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        return texto.toLowerCase()
                .replaceAll("[áàäâ]", "a")
                .replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i")
                .replaceAll("[óòöô]", "o")
                .replaceAll("[úùüû]", "u")
                .replaceAll("[ñ]", "n")
                .trim();
    }
    
    /**
     * Búsqueda en memoria: obtiene TODOS los productos y filtra en memoria
     */
    private List<Uniforme> busquedaEnMemoria(String query) {
        try {
            System.out.println("DEBUG: Búsqueda en memoria iniciada");
            List<Uniforme> todosLosProductos = uniformeRepository.findByActivoTrue();
            System.out.println("DEBUG: Total productos activos: " + todosLosProductos.size());
            
            if (todosLosProductos.isEmpty()) {
                System.out.println("DEBUG: No hay productos activos en la BD");
                return List.of();
            }
            
            String queryLimpio = query.toLowerCase().trim();
            String queryNormalizado = normalizarTexto(query);
            
            List<Uniforme> resultados = todosLosProductos.stream()
                .filter(u -> {
                    String nombre = u.getNombre() != null ? u.getNombre().toLowerCase() : "";
                    String codigo = u.getCodigo() != null ? u.getCodigo().toLowerCase() : "";
                    String categoria = u.getCategoria() != null ? u.getCategoria().toLowerCase() : "";
                    String descripcion = u.getDescripcion() != null ? u.getDescripcion().toLowerCase() : "";
                    
                    String nombreNormalizado = normalizarTexto(u.getNombre());
                    String categoriaNormalizada = normalizarTexto(u.getCategoria());
                    
                    // Múltiples formas de coincidencia
                    return codigo.equals(queryLimpio) ||
                           nombre.contains(queryLimpio) ||
                           categoria.contains(queryLimpio) ||
                           descripcion.contains(queryLimpio) ||
                           nombreNormalizado.contains(queryNormalizado) ||
                           categoriaNormalizada.contains(queryNormalizado) ||
                           nombre.startsWith(queryLimpio) ||
                           queryLimpio.contains(nombre.substring(0, Math.min(3, nombre.length())));
                })
                .toList();
                
            System.out.println("DEBUG: Productos filtrados en memoria: " + resultados.size());
            return resultados;
            
        } catch (Exception e) {
            System.out.println("DEBUG: Error en búsqueda en memoria: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
    
    /**
     * Búsqueda súper flexible: encuentra productos aunque haya coincidencia mínima
     */
    private List<Uniforme> busquedaSuperFlexible(String query) {
        try {
            List<Uniforme> todosLosUniformes = uniformeRepository.findByActivoTrue();
            String queryLimpio = query.toLowerCase().trim();
            
            if (queryLimpio.length() < 2) {
                return List.of(); // Query demasiado corta
            }
            
            return todosLosUniformes.stream()
                .filter(u -> {
                    String nombre = u.getNombre() != null ? u.getNombre().toLowerCase() : "";
                    String categoria = u.getCategoria() != null ? u.getCategoria().toLowerCase() : "";
                    String codigo = u.getCodigo() != null ? u.getCodigo().toLowerCase() : "";
                    
                    // Coincidencia súper flexible
                    if (queryLimpio.length() >= 3) {
                        String subQuery = queryLimpio.substring(0, 3);
                        if (nombre.contains(subQuery) || categoria.contains(subQuery) || codigo.contains(subQuery)) {
                            return true;
                        }
                    }
                    
                    // Búsqueda por palabras individuales muy cortas
                    String[] palabras = queryLimpio.split("\\s+");
                    for (String palabra : palabras) {
                        if (palabra.length() >= 2 && (nombre.contains(palabra) || categoria.contains(palabra))) {
                            return true;
                        }
                    }
                    
                    // Coincidencia de letras iniciales
                    String inicialesNombre = extraerIniciales(nombre);
                    String inicialesQuery = extraerIniciales(queryLimpio);
                    if (inicialesNombre.contains(inicialesQuery) || inicialesQuery.contains(inicialesNombre)) {
                        return true;
                    }
                    
                    return false;
                })
                .toList();
        } catch (Exception e) {
            System.out.println("DEBUG: Error búsqueda súper flexible: " + e.getMessage());
            return List.of();
        }
    }
    
    private String extraerIniciales(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        String[] palabras = texto.trim().split("\\s+");
        StringBuilder iniciales = new StringBuilder();
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                iniciales.append(palabra.charAt(0));
            }
        }
        return iniciales.toString().toLowerCase();
    }
    
    /**
     * Fallback final: si no encuentra nada, devuelve productos que tengan al menos una letra en común
     */
    private List<Uniforme> fallbackFinal(String query) {
        try {
            System.out.println("DEBUG: Ejecutando fallback final para: " + query);
            List<Uniforme> todosLosProductos = uniformeRepository.findByActivoTrue();
            
            if (todosLosProductos.isEmpty()) {
                System.out.println("DEBUG: No hay productos en la base de datos");
                return List.of();
            }
            
            // Si el query es muy corto, devolver algunos productos al azar
            if (query.trim().length() <= 2) {
                System.out.println("DEBUG: Query muy corto, devolviendo primeros 5 productos");
                return todosLosProductos.stream().limit(5).toList();
            }
            
            String queryLimpio = query.toLowerCase().trim();
            
            // Buscar productos que tengan al menos el 30% de las letras del query
            List<Uniforme> candidatos = todosLosProductos.stream()
                .filter(u -> {
                    String nombre = u.getNombre() != null ? u.getNombre().toLowerCase() : "";
                    if (nombre.isEmpty()) return false;
                    
                    // Contar letras en común
                    int letrasEnComun = 0;
                    for (char c : queryLimpio.toCharArray()) {
                        if (nombre.indexOf(c) >= 0) {
                            letrasEnComun++;
                        }
                    }
                    
                    double porcentaje = (double) letrasEnComun / queryLimpio.length();
                    return porcentaje >= 0.3; // Al menos 30% de coincidencia
                })
                .limit(10) // Máximo 10 productos
                .toList();
                
            if (!candidatos.isEmpty()) {
                System.out.println("DEBUG: Fallback encontró " + candidatos.size() + " productos con coincidencia parcial");
                return candidatos;
            }
            
            // Si aún no encuentra nada, devolver los primeros 3 productos disponibles
            System.out.println("DEBUG: Sin coincidencias, devolviendo primeros 3 productos");
            return todosLosProductos.stream().limit(3).toList();
            
        } catch (Exception e) {
            System.out.println("DEBUG: Error en fallback final: " + e.getMessage());
            return List.of();
        }
    }

    @Override
    public List<Uniforme> obtenerUniformesBajoStock() {
        return uniformeRepository.findByStockActualLessThanEqualStockMinimo(org.springframework.data.domain.PageRequest.of(0, 100)).getContent();
    }
}

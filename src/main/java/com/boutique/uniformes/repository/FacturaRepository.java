package com.boutique.uniformes.repository;

import com.boutique.uniformes.domain.Factura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    /**
     * Buscar factura por número de factura
     */
    Optional<Factura> findByNumeroFactura(String numeroFactura);

    /**
     * Buscar facturas por cliente
     */
    @Query("SELECT f FROM Factura f JOIN FETCH f.cliente c WHERE c.id = :clienteId")
    List<Factura> findByClienteId(@Param("clienteId") Long clienteId);

    /**
     * Buscar facturas entre fechas
     */
    @Query("SELECT f FROM Factura f WHERE f.fechaFactura BETWEEN :fechaInicio AND :fechaFin ORDER BY f.fechaFactura DESC")
    Page<Factura> findByFechaFacturaBetween(@Param("fechaInicio") LocalDateTime fechaInicio, 
                                           @Param("fechaFin") LocalDateTime fechaFin, 
                                           Pageable pageable);

    /**
     * Buscar facturas por estado
     */
    @Query("SELECT f FROM Factura f WHERE f.estado = :estado ORDER BY f.fechaFactura DESC")
    Page<Factura> findByEstado(@Param("estado") Factura.EstadoFactura estado, Pageable pageable);

    /**
     * Buscar facturas con carga de relaciones para evitar LazyInitializationException
     */
    @Query("SELECT f FROM Factura f " +
           "JOIN FETCH f.cliente c " +
           "JOIN FETCH f.vendedor v " +
           "LEFT JOIN FETCH f.detalles d " +
           "LEFT JOIN FETCH d.uniforme u " +
           "WHERE f.id = :id")
    Optional<Factura> findByIdWithDetails(@Param("id") Long id);

    /**
     * Buscar todas las facturas con paginación y carga de relaciones
     */
    @Query("SELECT DISTINCT f FROM Factura f " +
           "JOIN FETCH f.cliente c " +
           "JOIN FETCH f.vendedor v " +
           "ORDER BY f.fechaFactura DESC")
    Page<Factura> findAllWithDetails(Pageable pageable);

    /**
     * Buscar facturas por término general (número, cliente, vendedor)
     */
    @Query("SELECT DISTINCT f FROM Factura f " +
           "JOIN FETCH f.cliente c " +
           "JOIN FETCH f.vendedor v " +
           "WHERE LOWER(f.numeroFactura) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(CONCAT(c.nombre, ' ', c.apellido)) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(v.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(v.apellido) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(CONCAT(v.nombre, ' ', v.apellido)) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "ORDER BY f.fechaFactura DESC")
    Page<Factura> findByTerminoGeneral(@Param("termino") String termino, Pageable pageable);

    /**
     * Obtener el último número de factura para generar el siguiente
     */
    @Query("SELECT f.numeroFactura FROM Factura f " +
           "WHERE f.numeroFactura LIKE 'FAC-%' " +
           "ORDER BY f.id DESC")
    List<String> findLastFacturaNumber();

    /**
     * Contar facturas por estado
     */
    @Query("SELECT COUNT(f) FROM Factura f WHERE f.estado = :estado")
    Long countByEstado(@Param("estado") Factura.EstadoFactura estado);

    /**
     * Obtener facturas del día actual
     */
    @Query("SELECT COUNT(f) FROM Factura f WHERE DATE(f.fechaFactura) = CURRENT_DATE")
    Long countFacturasHoy();

    /**
     * Verificar si existe una factura con el número dado
     */
    boolean existsByNumeroFactura(String numeroFactura);
}

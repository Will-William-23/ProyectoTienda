package com.boutique.uniformes.repository;

import com.boutique.uniformes.domain.DetalleFactura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleFacturaRepository extends JpaRepository<DetalleFactura, Long> {

    /**
     * Buscar detalles por factura ID
     */
    @Query("SELECT df FROM DetalleFactura df " +
           "JOIN FETCH df.uniforme u " +
           "WHERE df.factura.id = :facturaId")
    List<DetalleFactura> findByFacturaId(@Param("facturaId") Long facturaId);

    /**
     * Buscar detalles por uniforme ID
     */
    @Query("SELECT df FROM DetalleFactura df " +
           "JOIN FETCH df.factura f " +
           "WHERE df.uniforme.id = :uniformeId")
    List<DetalleFactura> findByUniformeId(@Param("uniformeId") Long uniformeId);

    /**
     * Eliminar detalles por factura ID
     */
    void deleteByFacturaId(Long facturaId);

    /**
     * Contar detalles por factura
     */
    @Query("SELECT COUNT(df) FROM DetalleFactura df WHERE df.factura.id = :facturaId")
    Long countByFacturaId(@Param("facturaId") Long facturaId);
}

package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Factura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface FacturaService {

    /**
     * Procesar una nueva factura
     */
    Factura procesarFactura(Factura factura);

    /**
     * Obtener factura por ID
     */
    Factura obtenerFacturaPorId(Long id);

    /**
     * Obtener factura por número
     */
    Factura obtenerFacturaPorNumero(String numeroFactura);

    /**
     * Obtener todas las facturas paginadas
     */
    Page<Factura> obtenerFacturasPaginadas(Pageable pageable);

    /**
     * Buscar facturas por término general
     */
    Page<Factura> buscarFacturas(String termino, Pageable pageable);

    /**
     * Obtener facturas entre fechas
     */
    Page<Factura> obtenerFacturasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable);

    /**
     * Actualizar factura
     */
    Factura actualizarFactura(Factura factura);

    /**
     * Cancelar factura
     */
    void cancelarFactura(Long id);

    /**
     * Anular factura
     */
    void anularFactura(Long id);

    /**
     * Generar próximo número de factura
     */
    String generarProximoNumeroFactura();

    /**
     * Obtener facturas por cliente
     */
    List<Factura> obtenerFacturasPorCliente(Long clienteId);

    /**
     * Enviar factura por correo
     */
    void enviarFacturaPorCorreo(Long facturaId);

    /**
     * Enviar factura con PDF por correo
     */
    void enviarFacturaConPDF(Long facturaId);

    /**
     * Validar factura antes de procesar
     */
    void validarFactura(Factura factura);
}

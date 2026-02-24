package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.Factura;
import java.io.ByteArrayInputStream;

public interface PDFService {
    
    /**
     * Genera un PDF de la factura desde Venta (compatibilidad legacy)
     * @param venta La venta/factura a convertir a PDF
     * @return ByteArrayInputStream con el contenido del PDF
     */
    ByteArrayInputStream generarFacturaPDF(Venta venta);
    
    /**
     * Genera un PDF de la factura desde Factura (nueva implementación)
     * @param factura La factura a convertir a PDF
     * @return ByteArrayInputStream con el contenido del PDF
     */
    ByteArrayInputStream generarFacturaPDF(Factura factura);
}

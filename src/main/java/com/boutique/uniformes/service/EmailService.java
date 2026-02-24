package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.Factura;
import jakarta.mail.MessagingException;
import java.io.ByteArrayInputStream;

public interface EmailService {
    
    /**
     * Envía una factura por correo electrónico al cliente (versión legacy con Venta)
     * @param venta La venta/factura a enviar
     * @throws MessagingException Si hay un error al enviar el correo
     */
    void enviarFacturaPorCorreo(Venta venta) throws MessagingException;
    
    /**
     * Envía una factura por correo electrónico al cliente (nueva versión con Factura)
     * @param factura La factura a enviar
     * @throws MessagingException Si hay un error al enviar el correo
     */
    void enviarFactura(Factura factura) throws MessagingException;
    
    /**
     * Envía una factura por correo electrónico con PDF adjunto (versión legacy)
     * @param venta La venta/factura a enviar
     * @param pdfContent El contenido del PDF como InputStream
     * @throws MessagingException Si hay un error al enviar el correo
     */
    void enviarFacturaConPDF(Venta venta, ByteArrayInputStream pdfContent) throws MessagingException;
    
    /**
     * Envía una factura por correo electrónico con PDF adjunto (nueva versión)
     * @param factura La factura a enviar
     * @throws MessagingException Si hay un error al enviar el correo
     */
    void enviarFacturaConPDF(Factura factura) throws MessagingException;
    
    /**
     * Envía un correo de confirmación de compra
     * @param venta La venta realizada
     * @throws MessagingException Si hay un error al enviar el correo
     */
    void enviarConfirmacionCompra(Venta venta) throws MessagingException;
}

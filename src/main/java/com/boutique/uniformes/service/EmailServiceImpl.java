package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.DetalleVenta;
import com.boutique.uniformes.domain.Factura;
import com.boutique.uniformes.domain.DetalleFactura;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class EmailServiceImpl implements EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);
    
    @Autowired
    private DynamicMailConfigService dynamicMailConfigService;
    
    @Override
    public void enviarFacturaPorCorreo(Venta venta) throws MessagingException {
        logger.info("Enviando factura por correo a: {}", venta.getCliente().getEmail());
        
        JavaMailSender mailSender = dynamicMailConfigService.createMailSender();
        String fromEmail = dynamicMailConfigService.getFromEmail();
        String appName = dynamicMailConfigService.getAppName();
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(venta.getCliente().getEmail());
        helper.setSubject("Factura " + venta.getNumeroFactura() + " - " + appName);
        
        String htmlContent = generarContenidoFactura(venta);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
        logger.info("Factura enviada exitosamente a: {}", venta.getCliente().getEmail());
    }
    
    @Override
    public void enviarFacturaConPDF(Venta venta, ByteArrayInputStream pdfContent) throws MessagingException {
        logger.info("Enviando factura con PDF a: {}", venta.getCliente().getEmail());
        
        JavaMailSender mailSender = dynamicMailConfigService.createMailSender();
        String fromEmail = dynamicMailConfigService.getFromEmail();
        String appName = dynamicMailConfigService.getAppName();
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(venta.getCliente().getEmail());
        helper.setSubject("Factura " + venta.getNumeroFactura() + " - " + appName);
        
        String htmlContent = generarContenidoFactura(venta);
        helper.setText(htmlContent, true);
        
        // Adjuntar PDF
        helper.addAttachment("Factura_" + venta.getNumeroFactura() + ".pdf", 
                           () -> pdfContent, "application/pdf");
        
        mailSender.send(message);
        logger.info("Factura con PDF enviada exitosamente a: {}", venta.getCliente().getEmail());
    }
    
    @Override
    public void enviarConfirmacionCompra(Venta venta) throws MessagingException {
        logger.info("Enviando confirmación de compra a: {}", venta.getCliente().getEmail());
        
        JavaMailSender mailSender = dynamicMailConfigService.createMailSender();
        String fromEmail = dynamicMailConfigService.getFromEmail();
        String appName = dynamicMailConfigService.getAppName();
        
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(venta.getCliente().getEmail());
        helper.setSubject("Confirmación de compra - " + appName);
        
        String htmlContent = generarContenidoConfirmacion(venta);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
        logger.info("Confirmación de compra enviada exitosamente a: {}", venta.getCliente().getEmail());
    }
    
    // --- Implementación para Factura ---
    @Override
    public void enviarFactura(Factura factura) throws MessagingException {
        logger.info("Enviando factura por correo a: {}", factura.getCliente().getEmail());
        JavaMailSender mailSender = dynamicMailConfigService.createMailSender();
        String fromEmail = dynamicMailConfigService.getFromEmail();
        String appName = dynamicMailConfigService.getAppName();
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(factura.getCliente().getEmail());
        helper.setSubject("Factura " + factura.getNumeroFactura() + " - " + appName);
        String htmlContent = generarContenidoFactura(factura);
        helper.setText(htmlContent, true);
        mailSender.send(message);
        logger.info("Factura enviada exitosamente a: {}", factura.getCliente().getEmail());
    }

    @Override
    public void enviarFacturaConPDF(Factura factura) throws MessagingException {
        logger.info("Enviando factura con PDF a: {}", factura.getCliente().getEmail());
        JavaMailSender mailSender = dynamicMailConfigService.createMailSender();
        String fromEmail = dynamicMailConfigService.getFromEmail();
        String appName = dynamicMailConfigService.getAppName();
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(factura.getCliente().getEmail());
        helper.setSubject("Factura " + factura.getNumeroFactura() + " - " + appName);
        String htmlContent = generarContenidoFactura(factura);
        helper.setText(htmlContent, true);
        // Generar PDF
        ByteArrayInputStream pdfContent = new PDFServiceImpl().generarFacturaPDF(factura);
        helper.addAttachment("Factura_" + factura.getNumeroFactura() + ".pdf", () -> pdfContent, "application/pdf");
        mailSender.send(message);
        logger.info("Factura con PDF enviada exitosamente a: {}", factura.getCliente().getEmail());
    }

    // Generar contenido HTML para Factura
    private String generarContenidoFactura(Factura factura) {
        String appName = dynamicMailConfigService.getAppName();
        NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n")
            .append("<html>\n")
            .append("<head>\n")
            .append("<meta charset=\"UTF-8\">\n")
            .append("<title>Factura</title>\n")
            .append("<style>\n")
            .append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }\n")
            .append(".container { max-width: 800px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n")
            .append(".header { text-align: center; margin-bottom: 30px; border-bottom: 2px solid #007bff; padding-bottom: 20px; }\n")
            .append(".header h1 { color: #007bff; margin: 0; }\n")
            .append(".header p { color: #666; margin: 5px 0; }\n")
            .append(".info-section { display: flex; justify-content: space-between; margin-bottom: 30px; }\n")
            .append(".info-box { background-color: #f8f9fa; padding: 15px; border-radius: 5px; width: 48%; }\n")
            .append(".info-box h3 { margin-top: 0; color: #333; }\n")
            .append(".products-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }\n")
            .append(".products-table th, .products-table td { border: 1px solid #ddd; padding: 12px; text-align: left; }\n")
            .append(".products-table th { background-color: #007bff; color: white; }\n")
            .append(".total-section { text-align: right; margin-top: 20px; }\n")
            .append(".total-row { display: flex; justify-content: space-between; margin: 5px 0; }\n")
            .append(".total-final { font-size: 1.2em; font-weight: bold; color: #007bff; border-top: 2px solid #007bff; padding-top: 10px; }\n")
            .append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; }\n")
            .append("</style>\n")
            .append("</head>\n")
            .append("<body>\n")
            .append("<div class=\"container\">\n")
            .append("<div class=\"header\">\n")
            .append("<h1>").append(appName).append("</h1>\n")
            .append("<p>Uniformes Escolares y Empresariales</p>\n")
            .append("<p>Factura Electrónica</p>\n")
            .append("</div>\n")
            .append("<div class=\"info-section\">\n")
            .append("<div class=\"info-box\">\n")
            .append("<h3>Información del Cliente</h3>\n")
            .append("<p><strong>Nombre:</strong> ").append(factura.getCliente().getNombreCompleto()).append("</p>\n")
            .append("<p><strong>Documento:</strong> ").append(factura.getCliente().getDocumento()).append("</p>\n")
            .append("<p><strong>Email:</strong> ").append(factura.getCliente().getEmail()).append("</p>\n")
            .append("<p><strong>Teléfono:</strong> ").append(factura.getCliente().getTelefono()).append("</p>\n")
            .append("</div>\n")
            .append("<div class=\"info-box\">\n")
            .append("<h3>Información de la Factura</h3>\n")
            .append("<p><strong>Número:</strong> ").append(factura.getNumeroFactura()).append("</p>\n")
            .append("<p><strong>Fecha:</strong> ").append(factura.getFechaFactura().format(dateFormatter)).append("</p>\n")
            .append("<p><strong>Estado:</strong> ").append(factura.getEstado().name()).append("</p>\n")
            .append("<p><strong>Vendedor:</strong> ").append(factura.getVendedor().getNombreCompleto()).append("</p>\n")
            .append("</div>\n")
            .append("</div>\n")
            .append("<h3>Detalle de Productos</h3>\n")
            .append("<table class=\"products-table\">\n")
            .append("<thead>\n<tr>\n<th>Producto</th>\n<th>Cantidad</th>\n<th>Precio Unitario</th>\n<th>Descuento</th>\n<th>Subtotal</th>\n</tr>\n</thead>\n<tbody>\n");
        // Agregar productos
        if (factura.getDetalles() != null) {
            for (com.boutique.uniformes.domain.DetalleFactura detalle : factura.getDetalles()) {
                html.append("<tr>")
                    .append("<td>").append(detalle.getUniforme().getNombre()).append("</td>")
                    .append("<td>").append(detalle.getCantidad()).append("</td>")
                    .append("<td>").append(moneyFormat.format(detalle.getPrecioUnitario())).append("</td>")
                    .append("<td>").append(moneyFormat.format(detalle.getDescuentoLinea())).append("</td>")
                    .append("<td>").append(moneyFormat.format(detalle.getSubtotal())).append("</td>")
                    .append("</tr>");
            }
        }
        html.append("</tbody>\n</table>\n")
            .append("<div class=\"total-section\">\n")
            .append("<div class=\"total-row\">\n<span>Subtotal:</span>\n<span>")
            .append(moneyFormat.format(factura.getSubtotal())).append("</span>\n</div>\n")
            .append("<div class=\"total-row\">\n<span>Descuento:</span>\n<span>")
            .append(moneyFormat.format(factura.getDescuento())).append("</span>\n</div>\n")
            .append("<div class=\"total-row\">\n<span>IVA (19%):</span>\n<span>")
            .append(moneyFormat.format(factura.getImpuesto())).append("</span>\n</div>\n")
            .append("<div class=\"total-row total-final\">\n<span>TOTAL:</span>\n<span>")
            .append(moneyFormat.format(factura.getTotal())).append("</span>\n</div>\n")
            .append("</div>\n")
            .append("<div class=\"footer\">\n")
            .append("<p>Gracias por su compra. Esta es una factura electrónica generada automáticamente.</p>\n")
            .append("<p>Para consultas o reclamos, contáctenos a través de nuestros canales oficiales.</p>\n")
            .append("</div>\n</div>\n</body>\n</html>");
        return html.toString();
    }
    
    private String generarContenidoFactura(Venta venta) {
        String appName = dynamicMailConfigService.getAppName();
        NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n")
            .append("<html>\n")
            .append("<head>\n")
            .append("<meta charset=\"UTF-8\">\n")
            .append("<title>Factura</title>\n")
            .append("<style>\n")
            .append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }\n")
            .append(".container { max-width: 800px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n")
            .append(".header { text-align: center; margin-bottom: 30px; border-bottom: 2px solid #007bff; padding-bottom: 20px; }\n")
            .append(".header h1 { color: #007bff; margin: 0; }\n")
            .append(".header p { color: #666; margin: 5px 0; }\n")
            .append(".info-section { display: flex; justify-content: space-between; margin-bottom: 30px; }\n")
            .append(".info-box { background-color: #f8f9fa; padding: 15px; border-radius: 5px; width: 48%; }\n")
            .append(".info-box h3 { margin-top: 0; color: #333; }\n")
            .append(".products-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }\n")
            .append(".products-table th, .products-table td { border: 1px solid #ddd; padding: 12px; text-align: left; }\n")
            .append(".products-table th { background-color: #007bff; color: white; }\n")
            .append(".total-section { text-align: right; margin-top: 20px; }\n")
            .append(".total-row { display: flex; justify-content: space-between; margin: 5px 0; }\n")
            .append(".total-final { font-size: 1.2em; font-weight: bold; color: #007bff; border-top: 2px solid #007bff; padding-top: 10px; }\n")
            .append(".footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; }\n")
            .append("</style>\n")
            .append("</head>\n")
            .append("<body>\n")
            .append("<div class=\"container\">\n")
            .append("<div class=\"header\">\n")
            .append("<h1>").append(appName).append("</h1>\n")
            .append("<p>Uniformes Escolares y Empresariales</p>\n")
            .append("<p>Factura Electrónica</p>\n")
            .append("</div>\n")
            .append("<div class=\"info-section\">\n")
            .append("<div class=\"info-box\">\n")
            .append("<h3>Información del Cliente</h3>\n")
            .append("<p><strong>Nombre:</strong> ").append(venta.getCliente().getNombreCompleto()).append("</p>\n")
            .append("<p><strong>Documento:</strong> ").append(venta.getCliente().getDocumento()).append("</p>\n")
            .append("<p><strong>Email:</strong> ").append(venta.getCliente().getEmail()).append("</p>\n")
            .append("<p><strong>Teléfono:</strong> ").append(venta.getCliente().getTelefono()).append("</p>\n")
            .append("</div>\n")
            .append("<div class=\"info-box\">\n")
            .append("<h3>Información de la Factura</h3>\n")
            .append("<p><strong>Número:</strong> ").append(venta.getNumeroFactura()).append("</p>\n")
            .append("<p><strong>Fecha:</strong> ").append(venta.getFechaVenta().format(dateFormatter)).append("</p>\n")
            .append("<p><strong>Estado:</strong> ").append(venta.getEstado().name()).append("</p>\n")
            .append("<p><strong>Vendedor:</strong> ").append(venta.getVendedor().getNombreCompleto()).append("</p>\n")
            .append("</div>\n")
            .append("</div>\n")
            .append("<h3>Detalle de Productos</h3>\n")
            .append("<table class=\"products-table\">\n")
            .append("<thead>\n<tr>\n<th>Producto</th>\n<th>Cantidad</th>\n<th>Precio Unitario</th>\n<th>Subtotal</th>\n</tr>\n</thead>\n<tbody>\n");
        if (venta.getDetalles() != null) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                html.append("<tr>")
                    .append("<td>").append(detalle.getUniforme().getNombre()).append("</td>")
                    .append("<td>").append(detalle.getCantidad()).append("</td>")
                    .append("<td>").append(moneyFormat.format(detalle.getPrecioUnitario())).append("</td>")
                    .append("<td>").append(moneyFormat.format(detalle.getSubtotal())).append("</td>")
                    .append("</tr>");
            }
        }
        html.append("</tbody>\n</table>\n")
            .append("<div class=\"total-section\">\n")
            .append("<div class=\"total-row\">\n<span>Subtotal:</span>\n<span>")
            .append(moneyFormat.format(venta.getSubtotal())).append("</span>\n</div>\n")
            .append("<div class=\"total-row\">\n<span>Descuento:</span>\n<span>")
            .append(moneyFormat.format(venta.getDescuento())).append("</span>\n</div>\n")
            .append("<div class=\"total-row\">\n<span>IVA (19%):</span>\n<span>")
            .append(moneyFormat.format(venta.getImpuesto())).append("</span>\n</div>\n")
            .append("<div class=\"total-row total-final\">\n<span>TOTAL:</span>\n<span>")
            .append(moneyFormat.format(venta.getTotal())).append("</span>\n</div>\n")
            .append("</div>\n")
            .append("<div class=\"footer\">\n")
            .append("<p>Gracias por su compra. Esta es una factura electrónica generada automáticamente.</p>\n")
            .append("<p>Para consultas o reclamos, contáctenos a través de nuestros canales oficiales.</p>\n")
            .append("</div>\n</div>\n</body>\n</html>");
        return html.toString();
    }
    
    private String generarContenidoConfirmacion(Venta venta) {
        String appName = dynamicMailConfigService.getAppName();
        NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n")
            .append("<html>\n")
            .append("<head>\n")
            .append("<meta charset=\"UTF-8\">\n")
            .append("<title>Confirmación de Compra</title>\n")
            .append("<style>\n")
            .append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f5f5f5; }\n")
            .append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 30px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }\n")
            .append(".header { text-align: center; margin-bottom: 30px; }\n")
            .append(".header h1 { color: #28a745; margin: 0; }\n")
            .append(".success-icon { font-size: 48px; color: #28a745; margin-bottom: 20px; }\n")
            .append(".info-box { background-color: #f8f9fa; padding: 20px; border-radius: 5px; margin: 20px 0; }\n")
            .append(".footer { text-align: center; margin-top: 30px; color: #666; }\n")
            .append("</style>\n")
            .append("</head>\n")
            .append("<body>\n")
            .append("<div class=\"container\">\n")
            .append("<div class=\"header\">\n")
            .append("<div class=\"success-icon\">✅</div>\n")
            .append("<h1>¡Compra Confirmada!</h1>\n")
            .append("<p>Estimado(a) ").append(venta.getCliente().getNombreCompleto()).append("</p>\n")
            .append("</div>\n")
            .append("<div class=\"info-box\">\n")
            .append("<h3>Resumen de su compra:</h3>\n")
            .append("<p><strong>Número de Factura:</strong> ").append(venta.getNumeroFactura()).append("</p>\n")
            .append("<p><strong>Fecha:</strong> ").append(venta.getFechaVenta().format(dateFormatter)).append("</p>\n")
            .append("<p><strong>Total:</strong> ").append(moneyFormat.format(venta.getTotal())).append("</p>\n")
            .append("</div>\n")
            .append("<p>Su compra ha sido procesada exitosamente. Recibirá la factura detallada en un correo separado.</p>\n")
            .append("<div class=\"footer\">\n")
            .append("<p>Gracias por elegir ").append(appName).append("</p>\n")
            .append("<p>Para consultas, contáctenos a través de nuestros canales oficiales.</p>\n")
            .append("</div>\n")
            .append("</div>\n")
            .append("</body>\n")
            .append("</html>");
        
        return html.toString();
    }
}

package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Venta;
import com.boutique.uniformes.domain.DetalleVenta;
import com.boutique.uniformes.domain.Factura;
import com.boutique.uniformes.domain.DetalleFactura;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Service
public class PDFServiceImpl implements PDFService {
    
    private static final Logger logger = LoggerFactory.getLogger(PDFServiceImpl.class);
    
    @Autowired
    private DynamicMailConfigService dynamicMailConfigService;
    
    @Override
    public ByteArrayInputStream generarFacturaPDF(Venta venta) {
        logger.info("Generando PDF para factura: {}", venta.getNumeroFactura());
        
        String appName = dynamicMailConfigService.getAppName();
        
        try {
            Document document = new Document(PageSize.A4);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            
            document.open();
            
            // Configurar fuentes
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new BaseColor(25, 64, 175));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 14, new BaseColor(75, 85, 99));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            
            NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            // Encabezado principal con estilo profesional
            Paragraph title = new Paragraph(appName.toUpperCase(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);
            document.add(title);
            
            Paragraph subtitle = new Paragraph("Especialistas en Uniformes Escolares y Empresariales", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);
            
            // Línea decorativa
            Paragraph line = new Paragraph("═══════════════════════════════════════════════════════════════", normalFont);
            line.setAlignment(Element.ALIGN_CENTER);
            line.setSpacingAfter(20);
            document.add(line);
            
            // Título de factura con estilo
            Paragraph facturaTitle = new Paragraph("FACTURA ELECTRÓNICA", headerFont);
            facturaTitle.setAlignment(Element.ALIGN_CENTER);
            facturaTitle.setSpacingAfter(20);
            document.add(facturaTitle);
            
            // Tabla con información del cliente y factura (mejorada)
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingBefore(10);
            infoTable.setSpacingAfter(20);
            
            // Configurar colores de fondo para las celdas de encabezado
            BaseColor headerBgColor = new BaseColor(240, 248, 255);
            
            // Información del cliente
            com.itextpdf.text.pdf.PdfPCell clientHeaderCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("INFORMACIÓN DEL CLIENTE", headerFont));
            clientHeaderCell.setBackgroundColor(headerBgColor);
            clientHeaderCell.setPadding(10);
            clientHeaderCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            infoTable.addCell(clientHeaderCell);
            
            com.itextpdf.text.pdf.PdfPCell invoiceHeaderCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("INFORMACIÓN DE LA FACTURA", headerFont));
            invoiceHeaderCell.setBackgroundColor(headerBgColor);
            invoiceHeaderCell.setPadding(10);
            invoiceHeaderCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            infoTable.addCell(invoiceHeaderCell);
            
            StringBuilder clienteInfo = new StringBuilder();
            clienteInfo.append("👤 Nombre: ").append(venta.getCliente().getNombreCompleto()).append("\n");
            clienteInfo.append("📄 Documento: ").append(venta.getCliente().getDocumento()).append("\n");
            clienteInfo.append("📧 Email: ").append(venta.getCliente().getEmail()).append("\n");
            clienteInfo.append("📞 Teléfono: ").append(venta.getCliente().getTelefono()).append("\n");
            clienteInfo.append("🏠 Dirección: ").append(venta.getCliente().getDireccion());
            
            StringBuilder facturaInfoText = new StringBuilder();
            facturaInfoText.append("🔢 Número: ").append(venta.getNumeroFactura()).append("\n");
            facturaInfoText.append("📅 Fecha: ").append(venta.getFechaVenta().format(dateFormatter)).append("\n");
            facturaInfoText.append("📊 Estado: ").append(venta.getEstado().name()).append("\n");
            facturaInfoText.append("👨‍💼 Vendedor: ").append(venta.getVendedor().getNombreCompleto());
            
            com.itextpdf.text.pdf.PdfPCell clientInfoCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(clienteInfo.toString(), normalFont));
            clientInfoCell.setPadding(10);
            infoTable.addCell(clientInfoCell);
            
            com.itextpdf.text.pdf.PdfPCell invoiceInfoCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(facturaInfoText.toString(), normalFont));
            invoiceInfoCell.setPadding(10);
            infoTable.addCell(invoiceInfoCell);
            
            document.add(infoTable);
            
            // Tabla de productos mejorada
            Paragraph productosTitle = new Paragraph("🛍️ DETALLE DE PRODUCTOS", headerFont);
            productosTitle.setSpacingBefore(15);
            productosTitle.setSpacingAfter(10);
            document.add(productosTitle);
            
            PdfPTable productTable = new PdfPTable(4);
            productTable.setWidthPercentage(100);
            productTable.setSpacingBefore(10);
            productTable.setSpacingAfter(20);
            
            // Configurar anchos de columnas
            float[] columnWidths = {40f, 15f, 20f, 25f};
            productTable.setWidths(columnWidths);
            
            BaseColor productHeaderBg = new BaseColor(67, 56, 202);
            
            // Encabezados de la tabla con estilo
            com.itextpdf.text.pdf.PdfPCell productHeader = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Producto", headerFont));
            productHeader.setBackgroundColor(productHeaderBg);
            productHeader.setPadding(8);
            productHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            productTable.addCell(productHeader);
            
            com.itextpdf.text.pdf.PdfPCell cantidadHeader = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Cantidad", headerFont));
            cantidadHeader.setBackgroundColor(productHeaderBg);
            cantidadHeader.setPadding(8);
            cantidadHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            productTable.addCell(cantidadHeader);
            
            com.itextpdf.text.pdf.PdfPCell precioHeader = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Precio Unit.", headerFont));
            precioHeader.setBackgroundColor(productHeaderBg);
            precioHeader.setPadding(8);
            precioHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            productTable.addCell(precioHeader);
            
            com.itextpdf.text.pdf.PdfPCell subtotalHeader = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Subtotal", headerFont));
            subtotalHeader.setBackgroundColor(productHeaderBg);
            subtotalHeader.setPadding(8);
            subtotalHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            productTable.addCell(subtotalHeader);
            
            // Agregar productos con colores alternados
            BaseColor lightGray = new BaseColor(248, 249, 250);
            int rowCount = 0;
            for (DetalleVenta detalle : venta.getDetalles()) {
                BaseColor rowColor = (rowCount % 2 == 0) ? BaseColor.WHITE : lightGray;
                
                com.itextpdf.text.pdf.PdfPCell productCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(detalle.getUniforme().getNombre(), normalFont));
                productCell.setBackgroundColor(rowColor);
                productCell.setPadding(6);
                productTable.addCell(productCell);
                
                com.itextpdf.text.pdf.PdfPCell cantidadCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(String.valueOf(detalle.getCantidad()), normalFont));
                cantidadCell.setBackgroundColor(rowColor);
                cantidadCell.setPadding(6);
                cantidadCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                productTable.addCell(cantidadCell);
                
                com.itextpdf.text.pdf.PdfPCell precioCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(detalle.getPrecioUnitario()), normalFont));
                precioCell.setBackgroundColor(rowColor);
                precioCell.setPadding(6);
                precioCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                productTable.addCell(precioCell);
                
                com.itextpdf.text.pdf.PdfPCell subtotalCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(detalle.getSubtotal()), normalFont));
                subtotalCell.setBackgroundColor(rowColor);
                subtotalCell.setPadding(6);
                subtotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                productTable.addCell(subtotalCell);
                
                rowCount++;
            }
            
            document.add(productTable);
            
            // Totales mejorados con estilo profesional
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(60);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setSpacingBefore(15);
            totalTable.setSpacingAfter(20);
            
            // Configurar anchos de columnas para totales
            float[] totalColumnWidths = {60f, 40f};
            totalTable.setWidths(totalColumnWidths);
            
            BaseColor totalBg = new BaseColor(245, 245, 245);
            BaseColor finalTotalBg = new BaseColor(67, 56, 202);
            
            // Subtotal
            com.itextpdf.text.pdf.PdfPCell subtotalLabelCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Subtotal:", normalFont));
            subtotalLabelCell.setBackgroundColor(totalBg);
            subtotalLabelCell.setPadding(8);
            subtotalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(subtotalLabelCell);
            
            com.itextpdf.text.pdf.PdfPCell subtotalValueCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(venta.getSubtotal()), normalFont));
            subtotalValueCell.setBackgroundColor(totalBg);
            subtotalValueCell.setPadding(8);
            subtotalValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(subtotalValueCell);
            
            // Descuento
            com.itextpdf.text.pdf.PdfPCell descuentoLabelCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("Descuento:", normalFont));
            descuentoLabelCell.setBackgroundColor(totalBg);
            descuentoLabelCell.setPadding(8);
            descuentoLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(descuentoLabelCell);
            
            com.itextpdf.text.pdf.PdfPCell descuentoValueCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(venta.getDescuento()), normalFont));
            descuentoValueCell.setBackgroundColor(totalBg);
            descuentoValueCell.setPadding(8);
            descuentoValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(descuentoValueCell);
            
            // IVA
            com.itextpdf.text.pdf.PdfPCell ivaLabelCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("IVA (19%):", normalFont));
            ivaLabelCell.setBackgroundColor(totalBg);
            ivaLabelCell.setPadding(8);
            ivaLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(ivaLabelCell);
            
            com.itextpdf.text.pdf.PdfPCell ivaValueCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(venta.getImpuesto()), normalFont));
            ivaValueCell.setBackgroundColor(totalBg);
            ivaValueCell.setPadding(8);
            ivaValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(ivaValueCell);
            
            // Total final con estilo destacado
            Font totalFinalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.WHITE);
            com.itextpdf.text.pdf.PdfPCell totalLabelCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("TOTAL A PAGAR:", totalFinalFont));
            totalLabelCell.setBackgroundColor(finalTotalBg);
            totalLabelCell.setPadding(10);
            totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(totalLabelCell);
            
            com.itextpdf.text.pdf.PdfPCell totalValueCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(venta.getTotal()), totalFinalFont));
            totalValueCell.setBackgroundColor(finalTotalBg);
            totalValueCell.setPadding(10);
            totalValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.addCell(totalValueCell);
            
            document.add(totalTable);
            
            // Pie de página mejorado
            Paragraph lineFooter = new Paragraph("═══════════════════════════════════════════════════════════════", normalFont);
            lineFooter.setAlignment(Element.ALIGN_CENTER);
            lineFooter.setSpacingBefore(20);
            lineFooter.setSpacingAfter(10);
            document.add(lineFooter);
            
            Paragraph footer1 = new Paragraph("✅ Gracias por su compra en " + appName, headerFont);
            footer1.setAlignment(Element.ALIGN_CENTER);
            footer1.setSpacingAfter(5);
            document.add(footer1);
            
            Paragraph footer2 = new Paragraph("📄 Esta es una factura electrónica generada automáticamente", normalFont);
            footer2.setAlignment(Element.ALIGN_CENTER);
            footer2.setSpacingAfter(5);
            document.add(footer2);
            
            Paragraph footer3 = new Paragraph("📞 Para dudas o reclamos contacte nuestro servicio al cliente", normalFont);
            footer3.setAlignment(Element.ALIGN_CENTER);
            footer3.setSpacingAfter(10);
            document.add(footer3);
            
            // Fecha de generación del PDF
            Paragraph generationDate = new Paragraph("Documento generado el: " + 
                java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), 
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY));
            generationDate.setAlignment(Element.ALIGN_CENTER);
            document.add(generationDate);
            
            document.close();
            
            logger.info("PDF generado exitosamente para factura: {}", venta.getNumeroFactura());
            return new ByteArrayInputStream(out.toByteArray());
            
        } catch (Exception e) {
            logger.error("Error generando PDF para factura: {}", venta.getNumeroFactura(), e);
            throw new RuntimeException("Error generando PDF", e);
        }
    }
    
    @Override
    public ByteArrayInputStream generarFacturaPDF(Factura factura) {
        logger.info("Generando PDF para factura: {}", factura.getNumeroFactura());
        
        String appName = dynamicMailConfigService.getAppName();
        
        try {
            Document document = new Document(PageSize.A4);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, out);
            
            document.open();
            
            // Configurar fuentes
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new BaseColor(25, 64, 175));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 14, new BaseColor(75, 85, 99));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            
            NumberFormat moneyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            // Encabezado principal con estilo profesional
            Paragraph title = new Paragraph(appName.toUpperCase(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10);
            document.add(title);
            
            // Subtítulo
            Paragraph subtitle = new Paragraph("FACTURA DE VENTA", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(20);
            document.add(subtitle);
            
            // Información de la factura en tabla
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1f, 1f});
            infoTable.setSpacingAfter(20);
            
            // Información izquierda
            Paragraph leftInfo = new Paragraph();
            leftInfo.add(new Chunk("FACTURA N°: ", headerFont));
            leftInfo.add(new Chunk(factura.getNumeroFactura(), normalFont));
            leftInfo.add(Chunk.NEWLINE);
            leftInfo.add(new Chunk("FECHA: ", headerFont));
            leftInfo.add(new Chunk(factura.getFechaFactura().format(dateFormatter), normalFont));
            leftInfo.add(Chunk.NEWLINE);
            leftInfo.add(new Chunk("ESTADO: ", headerFont));
            leftInfo.add(new Chunk(factura.getEstado().toString(), normalFont));
            
            // Información derecha (cliente)
            Paragraph rightInfo = new Paragraph();
            rightInfo.add(new Chunk("CLIENTE: ", headerFont));
            rightInfo.add(new Chunk(factura.getCliente().getNombreCompleto(), normalFont));
            rightInfo.add(Chunk.NEWLINE);
            if (factura.getCliente().getEmail() != null) {
                rightInfo.add(new Chunk("EMAIL: ", headerFont));
                rightInfo.add(new Chunk(factura.getCliente().getEmail(), normalFont));
                rightInfo.add(Chunk.NEWLINE);
            }
            if (factura.getCliente().getTelefono() != null) {
                rightInfo.add(new Chunk("TELÉFONO: ", headerFont));
                rightInfo.add(new Chunk(factura.getCliente().getTelefono(), normalFont));
                rightInfo.add(Chunk.NEWLINE);
            }
            rightInfo.add(new Chunk("VENDEDOR: ", headerFont));
            rightInfo.add(new Chunk(factura.getVendedor().getNombreCompleto(), normalFont));
            
            infoTable.addCell(new com.itextpdf.text.pdf.PdfPCell(leftInfo));
            infoTable.addCell(new com.itextpdf.text.pdf.PdfPCell(rightInfo));
            document.add(infoTable);
            
            // Tabla de detalles
            Paragraph detailsTitle = new Paragraph("DETALLE DE LA FACTURA", headerFont);
            detailsTitle.setSpacingAfter(10);
            document.add(detailsTitle);
            
            PdfPTable detailsTable = new PdfPTable(5);
            detailsTable.setWidthPercentage(100);
            detailsTable.setWidths(new float[]{3f, 1f, 1.5f, 1.5f, 1.5f});
            
            // Encabezados de la tabla
            detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("PRODUCTO", headerFont)));
            detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("CANT.", headerFont)));
            detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("PRECIO UNIT.", headerFont)));
            detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("DESCUENTO", headerFont)));
            detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("SUBTOTAL", headerFont)));
            
            // Agregar detalles
            if (factura.getDetalles() != null) {
                for (DetalleFactura detalle : factura.getDetalles()) {
                    detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(detalle.getUniforme().getNombre(), normalFont)));
                    detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(detalle.getCantidad().toString(), normalFont)));
                    detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(detalle.getPrecioUnitario()), normalFont)));
                    detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(
                        detalle.getDescuentoLinea() != null ? moneyFormat.format(detalle.getDescuentoLinea()) : "$0", normalFont)));
                    detailsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(detalle.getSubtotal()), normalFont)));
                }
            }
            
            detailsTable.setSpacingAfter(20);
            document.add(detailsTable);
            
            // Tabla de totales
            PdfPTable totalsTable = new PdfPTable(2);
            totalsTable.setWidthPercentage(50);
            totalsTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("SUBTOTAL:", headerFont)));
            totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(factura.getSubtotal()), normalFont)));
            
            if (factura.getDescuento() != null && factura.getDescuento().compareTo(java.math.BigDecimal.ZERO) > 0) {
                totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("DESCUENTO:", headerFont)));
                totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(factura.getDescuento()), normalFont)));
            }
            
            totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase("IMPUESTO (19%):", headerFont)));
            totalsTable.addCell(new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(factura.getImpuesto()), normalFont)));
            
            // Total con estilo destacado
            com.itextpdf.text.pdf.PdfPCell totalLabelCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase("TOTAL:", titleFont));
            totalLabelCell.setBackgroundColor(new BaseColor(240, 240, 240));
            com.itextpdf.text.pdf.PdfPCell totalValueCell = new com.itextpdf.text.pdf.PdfPCell(new Phrase(moneyFormat.format(factura.getTotal()), titleFont));
            totalValueCell.setBackgroundColor(new BaseColor(240, 240, 240));
            totalsTable.addCell(totalLabelCell);
            totalsTable.addCell(totalValueCell);
            
            document.add(totalsTable);
            
            // Observaciones si existen
            if (factura.getObservaciones() != null && !factura.getObservaciones().trim().isEmpty()) {
                Paragraph observations = new Paragraph();
                observations.setSpacingBefore(20);
                observations.add(new Chunk("OBSERVACIONES: ", headerFont));
                observations.add(new Chunk(factura.getObservaciones(), normalFont));
                document.add(observations);
            }
            
            // Pie de página
            Paragraph footer = new Paragraph("Gracias por su compra", subtitleFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            document.add(footer);
            
            document.close();
            
            logger.info("PDF generado exitosamente para factura: {}", factura.getNumeroFactura());
            return new ByteArrayInputStream(out.toByteArray());
            
        } catch (Exception e) {
            logger.error("Error generando PDF para factura: {}", factura.getNumeroFactura(), e);
            throw new RuntimeException("Error generando PDF", e);
        }
    }
}

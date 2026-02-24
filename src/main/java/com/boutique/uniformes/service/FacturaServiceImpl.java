package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.Factura;
import com.boutique.uniformes.domain.DetalleFactura;
import com.boutique.uniformes.repository.FacturaRepository;
import com.boutique.uniformes.repository.DetalleFacturaRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class FacturaServiceImpl implements FacturaService {

    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    private DetalleFacturaRepository detalleFacturaRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PDFService pdfService;

    @Override
    public Factura procesarFactura(Factura factura) {
        try {
            // Validar factura
            validarFactura(factura);

            // Generar número de factura si no existe
            if (factura.getNumeroFactura() == null || factura.getNumeroFactura().trim().isEmpty()) {
                factura.setNumeroFactura(generarProximoNumeroFactura());
            }

            // Establecer fecha si no existe
            if (factura.getFechaFactura() == null) {
                factura.setFechaFactura(LocalDateTime.now());
            }

            // Calcular totales
            calcularTotalesFactura(factura);

            // Guardar factura
            Factura facturaGuardada = facturaRepository.save(factura);

            // Procesar detalles
            if (factura.getDetalles() != null) {
                for (DetalleFactura detalle : factura.getDetalles()) {
                    detalle.setFactura(facturaGuardada);
                }
                detalleFacturaRepository.saveAll(factura.getDetalles());
            }

            return facturaGuardada;
        } catch (Exception e) {
            throw new RuntimeException("Error al procesar factura: " + e.getMessage(), e);
        }
    }

    @Override
    public Factura obtenerFacturaPorId(Long id) {
        return facturaRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con ID: " + id));
    }

    @Override
    public Factura obtenerFacturaPorNumero(String numeroFactura) {
        return facturaRepository.findByNumeroFactura(numeroFactura)
                .orElseThrow(() -> new RuntimeException("Factura no encontrada con número: " + numeroFactura));
    }

    @Override
    public Page<Factura> obtenerFacturasPaginadas(Pageable pageable) {
        return facturaRepository.findAllWithDetails(pageable);
    }

    @Override
    public Page<Factura> buscarFacturas(String termino, Pageable pageable) {
        return facturaRepository.findByTerminoGeneral(termino, pageable);
    }

    @Override
    public Page<Factura> obtenerFacturasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin, Pageable pageable) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(LocalTime.MAX);
        return facturaRepository.findByFechaFacturaBetween(inicio, fin, pageable);
    }

    @Override
    public Factura actualizarFactura(Factura factura) {
        try {
            // Verificar que la factura existe
            Factura facturaExistente = obtenerFacturaPorId(factura.getId());
            
            // Actualizar campos permitidos
            facturaExistente.setEstado(factura.getEstado());
            facturaExistente.setDescuento(factura.getDescuento());
            facturaExistente.setObservaciones(factura.getObservaciones());
            
            // Recalcular totales
            calcularTotalesFactura(facturaExistente);
            
            return facturaRepository.save(facturaExistente);
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar factura: " + e.getMessage(), e);
        }
    }

    @Override
    public void cancelarFactura(Long id) {
        try {
            Factura factura = obtenerFacturaPorId(id);
            factura.setEstado(Factura.EstadoFactura.CANCELADA);
            facturaRepository.save(factura);
        } catch (Exception e) {
            throw new RuntimeException("Error al cancelar factura: " + e.getMessage(), e);
        }
    }

    @Override
    public void anularFactura(Long id) {
        try {
            Factura factura = obtenerFacturaPorId(id);
            factura.setEstado(Factura.EstadoFactura.ANULADA);
            facturaRepository.save(factura);
        } catch (Exception e) {
            throw new RuntimeException("Error al anular factura: " + e.getMessage(), e);
        }
    }

    @Override
    public String generarProximoNumeroFactura() {
        try {
            List<String> ultimosNumeros = facturaRepository.findLastFacturaNumber();
            
            if (ultimosNumeros.isEmpty()) {
                return "FAC-001";
            }
            
            String ultimoNumero = ultimosNumeros.get(0);
            
            if (ultimoNumero.startsWith("FAC-")) {
                String numeroStr = ultimoNumero.substring(4);
                try {
                    int numero = Integer.parseInt(numeroStr);
                    return String.format("FAC-%03d", numero + 1);
                } catch (NumberFormatException e) {
                    // Si no se puede parsear, generar número basado en timestamp
                    return "FAC-" + String.format("%03d", (int)(System.currentTimeMillis() % 1000));
                }
            }
            
            return "FAC-001";
        } catch (Exception e) {
            // En caso de error, generar número único basado en timestamp
            return "FAC-" + String.format("%03d", (int)(System.currentTimeMillis() % 1000));
        }
    }

    @Override
    public List<Factura> obtenerFacturasPorCliente(Long clienteId) {
        return facturaRepository.findByClienteId(clienteId);
    }

    @Override
    public void enviarFacturaPorCorreo(Long facturaId) {
        try {
            Factura factura = obtenerFacturaPorId(facturaId);
            emailService.enviarFactura(factura);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar factura por correo: " + e.getMessage(), e);
        }
    }

    @Override
    public void enviarFacturaConPDF(Long facturaId) {
        try {
            Factura factura = obtenerFacturaPorId(facturaId);
            emailService.enviarFacturaConPDF(factura);
        } catch (Exception e) {
            throw new RuntimeException("Error al enviar factura con PDF: " + e.getMessage(), e);
        }
    }

    @Override
    public void validarFactura(Factura factura) {
        if (factura == null) {
            throw new IllegalArgumentException("La factura no puede ser nula");
        }
        
        if (factura.getCliente() == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        
        if (factura.getVendedor() == null) {
            throw new IllegalArgumentException("El vendedor es obligatorio");
        }
        
        if (factura.getDetalles() == null || factura.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("La factura debe tener al menos un detalle");
        }
        
        // Validar que todos los detalles tengan los datos requeridos
        for (DetalleFactura detalle : factura.getDetalles()) {
            if (detalle.getUniforme() == null) {
                throw new IllegalArgumentException("Todos los detalles deben tener un uniforme");
            }
            if (detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
            }
            if (detalle.getPrecioUnitario() == null || detalle.getPrecioUnitario().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El precio unitario debe ser mayor a cero");
            }
        }
    }

    private void calcularTotalesFactura(Factura factura) {
        if (factura.getDetalles() != null && !factura.getDetalles().isEmpty()) {
            BigDecimal subtotal = factura.getDetalles().stream()
                .map(DetalleFactura::getSubtotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            factura.setSubtotal(subtotal);
            
            // Calcular impuesto (19%)
            BigDecimal impuesto = subtotal.multiply(new BigDecimal("0.19"));
            factura.setImpuesto(impuesto);
            
            // Calcular total
            BigDecimal descuento = factura.getDescuento() != null ? factura.getDescuento() : BigDecimal.ZERO;
            BigDecimal total = subtotal.add(impuesto).subtract(descuento);
            factura.setTotal(total);
        }
    }
}

package com.boutique.uniformes.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FacturaDTO {
    public Long id;
    public String numeroFactura;
    public Long clienteId;
    public Long vendedorId;
    public LocalDateTime fechaVenta;
    public BigDecimal subtotal;
    public BigDecimal descuento;
    public BigDecimal impuesto;
    public BigDecimal total;
    public String estado;
    public List<DetalleVentaDTO> detalles;
}

class DetalleVentaDTO {
    public Long id;
    public Long uniformeId;
    public String nombreUniforme;
    public BigDecimal precioUnitario;
    public Integer cantidad;
    public BigDecimal subtotal;
}

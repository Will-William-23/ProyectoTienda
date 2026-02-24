package com.boutique.uniformes.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor 
@AllArgsConstructor
public class VentaRequestDTO {
    private Long id;
    private String numeroFactura;
    private Long clienteId;
    private String clienteCedula;
    private String clienteNombre;
    private String clienteApellido;
    private String clienteEmail;
    private String clienteTelefono;
    private String clienteDireccion;
    private Long vendedorId;
    private LocalDateTime fechaVenta;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal impuesto;
    private BigDecimal total;
    private String estado;
    private List<DetalleVentaRequestDTO> detalles;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetalleVentaRequestDTO {
        private Long id;
        private Long uniformeId;
        private String uniformeCodigo;
        private String uniformeNombre;
        private String uniformeDescripcion;
        private BigDecimal precioUnitario;
        private Integer cantidad;
        private BigDecimal subtotal;
    }
}
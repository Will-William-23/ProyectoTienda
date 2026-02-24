package com.boutique.uniformes.domain;

import com.boutique.uniformes.service.AuditService;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "detalle_facturas")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetalleFactura implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La factura es obligatoria")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false)
    private Factura factura;

    @NotNull(message = "El uniforme es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uniforme_id", nullable = false)
    private Uniforme uniforme;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser positiva")
    @Column(name = "cantidad")
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @Column(name = "precio_unitario", precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "descuento_linea", precision = 10, scale = 2)
    private BigDecimal descuentoLinea = BigDecimal.ZERO;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @Column(name = "updated_by")
    private String updatedBy;

    @PrePersist
    public void prePersist() {
        AuditService.setAuditFieldsOnCreate(this);
        calcularSubtotal();
    }
    
    @PreUpdate
    public void preUpdate() {
        AuditService.setAuditFieldsOnUpdate(this);
        calcularSubtotal();
    }

    private void calcularSubtotal() {
        if (cantidad != null && precioUnitario != null) {
            BigDecimal subtotalBase = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
            subtotal = subtotalBase.subtract(descuentoLinea != null ? descuentoLinea : BigDecimal.ZERO);
        }
    }

    // Métodos de conveniencia para mantener compatibilidad
    public Venta getVenta() {
        // Este método es para compatibilidad temporal
        return null;
    }

    public void setVenta(Venta venta) {
        // Este método es para compatibilidad temporal
    }

    // Getters y setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Factura getFactura() {
        return factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public Uniforme getUniforme() {
        return uniforme;
    }

    public void setUniforme(Uniforme uniforme) {
        this.uniforme = uniforme;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDescuentoLinea() {
        return descuentoLinea;
    }

    public void setDescuentoLinea(BigDecimal descuentoLinea) {
        this.descuentoLinea = descuentoLinea;
    }
}

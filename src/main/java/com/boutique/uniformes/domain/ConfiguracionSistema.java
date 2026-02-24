package com.boutique.uniformes.domain;

import com.boutique.uniformes.service.AuditService;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_sistema")
public class ConfiguracionSistema implements Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Información de la empresa
    @NotBlank(message = "El nombre de la empresa es obligatorio")
    @Column(name = "nombre_empresa")
    private String nombreEmpresa;

    @NotBlank(message = "La dirección es obligatoria")
    @Column(name = "direccion")
    private String direccion;

    @NotBlank(message = "El teléfono es obligatorio")
    @Column(name = "telefono")
    private String telefono;

    @Email(message = "El email debe ser válido")
    @NotBlank(message = "El email de contacto es obligatorio")
    @Column(name = "correo_contacto")
    private String correoContacto;

    @Column(name = "nit")
    private String nit;

    @Column(name = "ciudad")
    private String ciudad;

    // Configuración de correo SMTP
    @NotBlank(message = "El servidor SMTP es obligatorio")
    @Column(name = "smtp_host")
    private String smtpHost = "smtp.gmail.com";

    @NotNull(message = "El puerto SMTP es obligatorio")
    @Column(name = "smtp_port")
    private Integer smtpPort = 587;

    @Email(message = "El email SMTP debe ser válido")
    @NotBlank(message = "El usuario SMTP es obligatorio")
    @Column(name = "smtp_username")
    private String smtpUsername;

    @NotBlank(message = "La contraseña SMTP es obligatoria")
    @Column(name = "smtp_password")
    private String smtpPassword;

    @Column(name = "smtp_auth")
    private Boolean smtpAuth = true;

    @Column(name = "smtp_starttls")
    private Boolean smtpStarttls = true;

    @Column(name = "smtp_ssl_trust")
    private String smtpSslTrust = "smtp.gmail.com";

    // Configuración de facturación
    @Column(name = "prefijo_factura")
    private String prefijoFactura = "FAC";

    @Column(name = "iva_porcentaje")
    private Double ivaPorcentaje = 0.15;

    @Column(name = "activo")
    private Boolean activo = true;

    // Campos de auditoría
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(name = "created_by")
    private String createdBy;
    @Column(name = "updated_by")
    private String updatedBy;

    // Constructores
    public ConfiguracionSistema() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreEmpresa() { return nombreEmpresa; }
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getCorreoContacto() { return correoContacto; }
    public void setCorreoContacto(String correoContacto) { this.correoContacto = correoContacto; }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getSmtpHost() { return smtpHost; }
    public void setSmtpHost(String smtpHost) { this.smtpHost = smtpHost; }

    public Integer getSmtpPort() { return smtpPort; }
    public void setSmtpPort(Integer smtpPort) { this.smtpPort = smtpPort; }

    public String getSmtpUsername() { return smtpUsername; }
    public void setSmtpUsername(String smtpUsername) { this.smtpUsername = smtpUsername; }

    public String getSmtpPassword() { return smtpPassword; }
    public void setSmtpPassword(String smtpPassword) { this.smtpPassword = smtpPassword; }

    public Boolean getSmtpAuth() { return smtpAuth; }
    public void setSmtpAuth(Boolean smtpAuth) { this.smtpAuth = smtpAuth; }

    public Boolean getSmtpStarttls() { return smtpStarttls; }
    public void setSmtpStarttls(Boolean smtpStarttls) { this.smtpStarttls = smtpStarttls; }

    public String getSmtpSslTrust() { return smtpSslTrust; }
    public void setSmtpSslTrust(String smtpSslTrust) { this.smtpSslTrust = smtpSslTrust; }

    public String getPrefijoFactura() { return prefijoFactura; }
    public void setPrefijoFactura(String prefijoFactura) { this.prefijoFactura = prefijoFactura; }

    public Double getIvaPorcentaje() { return ivaPorcentaje; }
    public void setIvaPorcentaje(Double ivaPorcentaje) { this.ivaPorcentaje = ivaPorcentaje; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    @PrePersist
    public void prePersist() {
        AuditService.setAuditFieldsOnCreate(this);
    }

    @PreUpdate
    public void preUpdate() {
        AuditService.setAuditFieldsOnUpdate(this);
    }
}

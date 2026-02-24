package com.boutique.uniformes.service;

import com.boutique.uniformes.domain.ConfiguracionSistema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.util.Properties;

@Service
public class DynamicMailConfigService {
    
    @Autowired
    private ConfiguracionSistemaService configuracionService;
    
    /**
     * Crea un JavaMailSender configurado dinámicamente con los datos de la base de datos
     * @return JavaMailSender configurado
     */
    public JavaMailSender createMailSender() {
        ConfiguracionSistema config = configuracionService.obtenerConfiguracionActiva();
        return createMailSender(config);
    }
    
    /**
     * Crea un JavaMailSender configurado con una configuración específica
     * @param config Configuración específica a usar
     * @return JavaMailSender configurado
     */
    public JavaMailSender createMailSender(ConfiguracionSistema config) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(config.getSmtpHost());
        mailSender.setPort(config.getSmtpPort());
        mailSender.setUsername(config.getSmtpUsername());
        mailSender.setPassword(config.getSmtpPassword());
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", config.getSmtpAuth().toString());
        props.put("mail.smtp.starttls.enable", config.getSmtpStarttls().toString());
        props.put("mail.smtp.starttls.required", config.getSmtpStarttls().toString());
        props.put("mail.smtp.ssl.trust", config.getSmtpSslTrust());
        props.put("mail.debug", "false");
        
        return mailSender;
    }
    
    /**
     * Obtiene el email del remitente desde la configuración
     * @return Email del remitente
     */
    public String getFromEmail() {
        ConfiguracionSistema config = configuracionService.obtenerConfiguracionActiva();
        return config.getSmtpUsername();
    }
    
    /**
     * Obtiene el nombre de la empresa desde la configuración
     * @return Nombre de la empresa
     */
    public String getAppName() {
        ConfiguracionSistema config = configuracionService.obtenerConfiguracionActiva();
        return config.getNombreEmpresa();
    }
}

package com.boutique.uniformes.config;

import com.boutique.uniformes.domain.Rol;
import com.boutique.uniformes.repository.RolRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Componente que se ejecuta al iniciar la aplicación para inicializar datos básicos
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;

    @Override
    public void run(String... args) throws Exception {
        inicializarRoles();
    }

    private void inicializarRoles() {
        try {
            // Verificar si existe el rol ADMINISTRADOR
            if (rolRepository.findByNombre(Rol.NombreRol.ADMINISTRADOR).isEmpty()) {
                Rol rolAdmin = new Rol();
                rolAdmin.setNombre(Rol.NombreRol.ADMINISTRADOR);
                rolRepository.save(rolAdmin);
                log.info("Rol ADMINISTRADOR creado exitosamente");
            }

            // Verificar si existe el rol EMPLEADO
            if (rolRepository.findByNombre(Rol.NombreRol.EMPLEADO).isEmpty()) {
                Rol rolEmpleado = new Rol();
                rolEmpleado.setNombre(Rol.NombreRol.EMPLEADO);
                rolRepository.save(rolEmpleado);
                log.info("Rol EMPLEADO creado exitosamente");
            }

            log.info("Inicialización de roles completada");
        } catch (Exception e) {
            log.error("Error al inicializar roles: ", e);
        }
    }
}

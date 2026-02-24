package com.boutique.uniformes.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomOAuth2UserService oAuth2UserService;

    public SeguridadConfig(@Lazy CustomAuthenticationSuccessHandler successHandler,
                          @Lazy CustomOAuth2UserService oAuth2UserService) {
        this.successHandler = successHandler;
        this.oAuth2UserService = oAuth2UserService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", 
                               "/login", "/registro", "/error").permitAll()
                // Rutas de creación - ADMIN y EMPLEADO
                .requestMatchers("/clientes/nuevo", "/clientes/crear", "/clientes/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/uniformes/nuevo", "/uniformes/crear", "/uniformes/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/proveedores/nuevo", "/proveedores/crear", "/proveedores/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/inventario/nuevo", "/inventario/crear", "/inventario/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/empleados/nuevo", "/empleados/crear", "/empleados/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/ventas/nuevo", "/ventas/crear", "/ventas/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/asistencias/nuevo", "/asistencias/crear", "/asistencias/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                .requestMatchers("/api/ventas/guardar").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                
                // Rutas de edición y eliminación - Solo ADMIN
                .requestMatchers("/clientes/editar/**", "/clientes/actualizar/**", "/clientes/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/uniformes/editar/**", "/uniformes/actualizar/**", "/uniformes/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/proveedores/editar/**", "/proveedores/actualizar/**", "/proveedores/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/inventario/editar/**", "/inventario/actualizar/**", "/inventario/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/empleados/editar/**", "/empleados/actualizar/**", "/empleados/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/ventas/editar/**", "/ventas/actualizar/**", "/ventas/eliminar/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/asistencias/editar/**", "/asistencias/actualizar/**", "/asistencias/eliminar/**").hasRole("ADMINISTRADOR")
                
                // Rutas administrativas - Solo ADMIN
                .requestMatchers("/admin/**", "/usuarios/**", "/roles/**").hasRole("ADMINISTRADOR")
                
                // Analytics - Acceso para ADMIN y EMPLEADO
                .requestMatchers("/analytics/**").hasAnyRole("ADMINISTRADOR", "EMPLEADO")
                
                // Resto de rutas requieren autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .successHandler(successHandler)
                .permitAll()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(oAuth2UserService)
                )
                .successHandler(successHandler)
                .failureHandler((request, response, exception) -> {
                    System.out.println("OAuth2 Error: " + exception.getMessage());
                    exception.printStackTrace();
                    response.sendRedirect("/login?oauth2_error=true");
                })
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

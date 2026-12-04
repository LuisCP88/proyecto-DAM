package com.softworld.mvp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuración de seguridad del vertical slice (NFR-01).
 *
 * API REST sin estado: se desactiva CSRF porque no hay sesiones de navegador
 * (la autenticación es HTTP Basic por cabecera en cada petición, y el cliente
 * es una SPA React, no un formulario con cookies). Sin esta clase, Spring
 * Security aplica CSRF por defecto y bloquea todos los POST/PUT/DELETE.
 *
 * Swagger/OpenAPI queda abierto para consulta del contrato (RF-07);
 * el resto de la API exige autenticación.
 *
 * Los roles completos (comercial, soporte, administración) y JWT llegan
 * con la app móvil; decisión de proporcionalidad registrada en ADR-001.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/api/v1/openapi.json",
                    "/api/v1/swagger-ui.html",
                    "/api/v1/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}

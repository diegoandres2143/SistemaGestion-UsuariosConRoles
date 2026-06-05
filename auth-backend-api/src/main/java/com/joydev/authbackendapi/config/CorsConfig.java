package com.joydev.authbackendapi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")            // aplica a todos los endpoints que empiecen con /api
                .allowedOriginPatterns("*") 
                .allowedMethods("GET", "POST", "PUT", "DELETE")   // métodos HTTP permitidos
                .allowedHeaders("*")                              // todos los headers
                .allowCredentials(true);                          // si necesitas enviar cookies o credenciales
    }
}
package pe.edu.unasam.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * CORS: permite que el frontend consuma la API desde otro dominio. Sin esto,
 * el navegador bloquea las peticiones aunque el backend responda bien.
 *
 * Los dominios permitidos vienen de app.cors.origenes (variable CORS_ORIGINS,
 * separados por comas): en Railway, ms-cristian.asia; en local, también el
 * Vite de desarrollo (http://localhost:5173). Así no hay que tocar el código
 * al cambiar de dominio.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] origenes;

    public CorsConfig(@Value("${app.cors.origenes}") String origenes) {
        this.origenes = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(origenes)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "OPTIONS") // sin DELETE: el sistema no borra datos
                .allowedHeaders("*");
    }
}

package pe.edu.unasam.app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS: permite que el frontend React (Vite, http://localhost:5173)
 * consuma la API. Sin esto, el navegador bloquea las peticiones aunque
 * el backend responda bien.
 *
 * Al desplegar el frontend, agregar aquí su dominio real.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:5173", // Para tu desarrollo local
                        "https://react-app-production-0ba5.up.railway.app", // <- REEMPLAZA CON LA URL REAL DE TU FRONTEND
                        "https://ms-cristian.asia",
                        "https://www.ms-cristian.asia"
                )
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}

package pe.edu.unasam.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * La contraseña de la base de datos ya no está en application.properties.
 * Sin ella el backend arrancaba igual y fallaba recién en la primera
 * consulta ("Access denied"); así se detiene al iniciar con un mensaje claro.
 * Sirve con SPRING_DATASOURCE_PASSWORD (Railway) o DB_PASSWORD (local).
 */
@Component
public class ComprobarConfiguracion {

    public ComprobarConfiguracion(@Value("${spring.datasource.password:}") String claveBaseDeDatos) {
        if (claveBaseDeDatos.isBlank()) {
            throw new IllegalStateException("Falta la contraseña de la base de datos: define la variable de entorno "
                    + "DB_PASSWORD (o SPRING_DATASOURCE_PASSWORD). En IntelliJ: Run > Edit Configurations > "
                    + "Environment variables. En Railway: Variables del servicio.");
        }
    }
}

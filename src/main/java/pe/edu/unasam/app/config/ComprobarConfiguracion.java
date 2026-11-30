package pe.edu.unasam.app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * La contraseña de la base de datos ya no está en application.properties.
 * Sin DB_PASSWORD el backend arrancaba igual y fallaba recién en la primera
 * consulta ("Access denied"); así se detiene al iniciar con un mensaje claro.
 */
@Component
public class ComprobarConfiguracion {

    public ComprobarConfiguracion(@Value("${DB_PASSWORD:}") String claveBaseDeDatos) {
        if (claveBaseDeDatos.isBlank()) {
            throw new IllegalStateException("Falta la variable de entorno DB_PASSWORD (contraseña de la base de datos). "
                    + "En IntelliJ: Run > Edit Configurations > Environment variables. En Railway: Variables del servicio.");
        }
    }
}

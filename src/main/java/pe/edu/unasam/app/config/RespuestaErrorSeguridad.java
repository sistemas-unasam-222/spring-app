package pe.edu.unasam.app.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Los 401/403 de Spring Security salen antes de llegar a los controladores,
 * así que GlobalExceptionHandler no los ve y salían con el cuerpo vacío.
 * Aquí se escriben con el mismo formato JSON que el resto de errores
 * (timestamp, status, error, message, path).
 */
public final class RespuestaErrorSeguridad {

    private RespuestaErrorSeguridad() {
    }

    public static void escribir(HttpServletRequest req, HttpServletResponse res, HttpStatus estado, String mensaje)
            throws IOException {
        res.setStatus(estado.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now()
                + "\",\"status\":" + estado.value()
                + ",\"error\":\"" + estado.getReasonPhrase()
                + "\",\"message\":\"" + json(mensaje)
                + "\",\"path\":\"" + json(req.getRequestURI()) + "\"}");
    }

    private static String json(String texto) {
        return texto == null ? "" : texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

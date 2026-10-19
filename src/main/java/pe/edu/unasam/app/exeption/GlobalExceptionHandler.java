package pe.edu.unasam.app.exeption;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unasam.app.dto.ApiErrorResponse;

/**
 * Convierte las excepciones del backend en respuestas JSON claras
 * (ApiErrorResponse) con el código HTTP correcto, en vez de un error 500
 * genérico. Así el frontend puede mostrar el mensaje real, por ejemplo
 * "Ya existe un producto con ID: P0000001".
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoExeption.class)
    public ResponseEntity<ApiErrorResponse> noEncontrado(RecursoNoEncontradoExeption ex, HttpServletRequest req) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    @ExceptionHandler(RecursoDuplicadoExeption.class)
    public ResponseEntity<ApiErrorResponse> duplicado(RecursoDuplicadoExeption ex, HttpServletRequest req) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage(), req, null);
    }

    @ExceptionHandler(ReglaDeNegocioExeption.class)
    public ResponseEntity<ApiErrorResponse> reglaDeNegocio(ReglaDeNegocioExeption ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), req, null);
    }

    // Servicio externo (RENIEC/SUNAT) caído, sin token o sin conexión
    @ExceptionHandler(ServicioExternoExeption.class)
    public ResponseEntity<ApiErrorResponse> servicioExterno(ServicioExternoExeption ex, HttpServletRequest req) {
        return respuesta(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req, null);
    }

    // Errores de @Valid (campos obligatorios, formatos, etc.)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> validacion(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        String primero = errores.values().stream().findFirst().orElse("Datos inválidos");
        return respuesta(HttpStatus.BAD_REQUEST, primero, req, errores);
    }

    // JSON mal formado o tipos incorrectos (por ejemplo texto en un campo numérico)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, "El formato de los datos enviados no es válido", req, null);
    }

    // Por ejemplo, eliminar un producto que ya tiene ventas o compras registradas
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> integridad(DataIntegrityViolationException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.CONFLICT,
                "No se puede completar la operación porque el registro está relacionado con otros datos",
                req, null);
    }

    private ResponseEntity<ApiErrorResponse> respuesta(HttpStatus estado, String mensaje,
                                                       HttpServletRequest req, Map<String, String> validaciones) {
        ApiErrorResponse cuerpo = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(estado.value())
                .error(estado.getReasonPhrase())
                .message(mensaje)
                .path(req.getRequestURI())
                .validaciones(validaciones)
                .build();
        return ResponseEntity.status(estado).body(cuerpo);
    }
}

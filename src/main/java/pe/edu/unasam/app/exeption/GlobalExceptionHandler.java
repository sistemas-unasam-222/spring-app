package pe.edu.unasam.app.exeption;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.unasam.app.dto.ApiErrorResponse;

/**
 * Convierte las excepciones del backend en respuestas JSON claras
 * (ApiErrorResponse) con el código HTTP correcto, en vez de un error 500
 * genérico. Así el frontend puede mostrar el mensaje real, por ejemplo
 * "Ya existe un producto con ID: P0000001".
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CredencialesInvalidasExeption.class)
    public ResponseEntity<ApiErrorResponse> credenciales(CredencialesInvalidasExeption ex, HttpServletRequest req) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, null);
    }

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
    // Archivo más grande que spring.servlet.multipart.max-file-size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiErrorResponse> handleArchivoGrande(MaxUploadSizeExceededException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, "La imagen no debe pesar más de 5 MB", req, null);
    }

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
        // Se distingue el motivo real (antes todo salía como "relacionado con otros datos")
        String causa = String.valueOf(ex.getMostSpecificCause().getMessage());
        String mensaje;
        // No se muestran nombres de tablas ni columnas de la base de datos
        if (causa.contains("cannot be null")) {
            mensaje = "Falta un dato obligatorio";
        } else if (causa.contains("Data too long")) {
            mensaje = "Uno de los datos es más largo de lo permitido";
        } else if (causa.contains("Check constraint")) {
            mensaje = "Uno de los datos no tiene un valor permitido";
        } else if (causa.contains("uq_turno_colaborador_abierto")) {
            // Dos aperturas simultáneas: la base deja pasar solo una
            mensaje = "Ya tienes un turno de caja abierto. Ciérralo antes de abrir otro.";
        } else if (causa.contains("uq_turno_caja_abierta")) {
            mensaje = "Esa caja ya tiene un turno abierto.";
        } else if (causa.contains("Duplicate entry")) {
            mensaje = "Ya existe un registro con ese valor (dato repetido)";
        } else if (causa.contains("foreign key constraint")) {
            mensaje = "No se puede completar la operación porque el registro está relacionado con otros datos";
        } else {
            mensaje = "La base de datos rechazó la operación";
        }
        return respuesta(HttpStatus.CONFLICT, mensaje, req, null);
    }

    // Texto donde se esperaba un número en la URL (ej: /api/ventas/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST,
                "El valor '" + ex.getValue() + "' no es válido para '" + ex.getName() + "'", req, null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> faltaParametro(MissingServletRequestParameterException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, "Falta el parámetro '" + ex.getParameterName() + "'", req, null);
    }

    // Formulario de archivo sin la parte esperada (ej: subir imagen sin "archivo")
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiErrorResponse> faltaArchivo(MissingServletRequestPartException ex, HttpServletRequest req) {
        return respuesta(HttpStatus.BAD_REQUEST, "Falta el archivo '" + ex.getRequestPartName() + "'", req, null);
    }

    // Cualquier otro error. Los propios de Spring MVC (404 de ruta, 405 de
    // método, 415 de formato...) conservan su código; lo demás es un 500 con
    // un mensaje genérico (el detalle queda en el log del servidor, no se envía).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> inesperado(Exception ex, HttpServletRequest req) {
        if (ex instanceof ErrorResponse er) {
            HttpStatus estado = HttpStatus.resolve(er.getStatusCode().value());
            if (estado == null) estado = HttpStatus.BAD_REQUEST;
            String mensaje = switch (estado) {
                case NOT_FOUND -> "La ruta solicitada no existe";
                case METHOD_NOT_ALLOWED -> "Método HTTP no permitido en esta ruta";
                case UNSUPPORTED_MEDIA_TYPE -> "Formato de datos no soportado";
                default -> "La solicitud no es válida";
            };
            return respuesta(estado, mensaje, req, null);
        }
        log.error("Error inesperado en {} {}", req.getMethod(), req.getRequestURI(), ex);
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Intenta de nuevo o avisa al administrador.", req, null);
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

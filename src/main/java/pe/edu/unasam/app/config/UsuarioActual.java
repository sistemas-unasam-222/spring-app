package pe.edu.unasam.app.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Datos del usuario que hace la petición, leídos del token JWT
 * (ver AuthServiceImpl: claims "idtercero" y "rol").
 */
public final class UsuarioActual {

    private UsuarioActual() {
    }

    // idtercero del usuario logueado, o null si no hay sesión
    public static Long id() {
        Jwt jwt = jwt();
        if (jwt == null) return null;
        Object id = jwt.getClaim("idtercero");
        return id instanceof Number n ? n.longValue() : null;
    }

    // Código del rol (DUENO, CAJERO, VENDEDOR) o null
    public static String rol() {
        Jwt jwt = jwt();
        return jwt == null ? null : jwt.getClaimAsString("rol");
    }

    public static boolean esDueno() {
        return "DUENO".equals(rol());
    }

    private static Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof Jwt jwt ? jwt : null;
    }
}

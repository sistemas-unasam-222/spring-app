package pe.edu.unasam.app.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.edu.unasam.app.repository.UsuariosRespository;

import java.io.IOException;

/**
 * El token JWT dura horas y no se puede "anular". Si el dueño deshabilita a
 * un usuario mientras tiene la sesión abierta, este filtro corta sus
 * peticiones con 401 (el frontend lo lleva al login, donde ya no puede entrar).
 * Corre después de validar el token; solo lee la columna "activo" del usuario.
 */
public class FiltroUsuarioActivo extends OncePerRequestFilter {

    private final UsuariosRespository usuariosRespository;

    public FiltroUsuarioActivo(UsuariosRespository usuariosRespository) {
        this.usuariosRespository = usuariosRespository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Long id = UsuarioActual.id();
        boolean deshabilitado = id != null
                && usuariosRespository.estaActivo(id).map(activo -> !activo).orElse(false);

        if (deshabilitado) {
            SecurityContextHolder.clearContext();
            RespuestaErrorSeguridad.escribir(request, response, HttpStatus.UNAUTHORIZED,
                    "Tu usuario está deshabilitado. Comunícate con el dueño.");
            return;
        }
        chain.doFilter(request, response);
    }
}

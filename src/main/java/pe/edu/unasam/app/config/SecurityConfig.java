package pe.edu.unasam.app.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import pe.edu.unasam.app.repository.UsuariosRespository;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;

/**
 * Seguridad de la API: login con usuario y contraseña (BCrypt) que devuelve
 * un token JWT; cada petición lo envía en "Authorization: Bearer ...".
 *
 * Roles (tabla roles): DUENO (todo), CAJERO (vende y maneja la caja) y
 * VENDEDOR (vende con la caja ya abierta). El rol viaja dentro del token.
 */
@Slf4j
@Configuration
public class SecurityConfig {

    private static final String DUENO = "DUENO";

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http, UsuariosRespository usuariosRespository) throws Exception {
        // Después de validar el token: corta las sesiones de usuarios deshabilitados
        http.addFilterAfter(new FiltroUsuarioActivo(usuariosRespository), BearerTokenAuthenticationFilter.class);
        http
                // API sin sesión ni cookies: CSRF no aplica
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // ---- Público
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/tienda/**").permitAll() // tienda en línea
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()

                        // ---- Regla de negocio: la base recolecta datos y no se borra
                        //      nada (ventas se anulan, productos se desactivan por
                        //      estado). Ningún DELETE está permitido, ni para el dueño.
                        .requestMatchers(HttpMethod.DELETE, "/**").denyAll()

                        // ---- Caja: cada usuario abre, cierra y registra movimientos en
                        //      SU turno (los servicios validan que el turno sea propio)
                        .requestMatchers(HttpMethod.POST, "/api/turnos-caja/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/turnos-caja/**").authenticated()
                        .requestMatchers("/api/movimientos-caja/**").authenticated()

                        // ---- Anular ventas: dueño siempre; cajero con el turno abierto;
                        //      vendedor solo sus ventas con su turno abierto (ver VentasServiceImpl)
                        .requestMatchers(HttpMethod.POST, "/api/ventas/*/anular").authenticated()

                        // ---- Vender (cualquier usuario del personal)
                        .requestMatchers("/api/auth/**", "/api/ventas/**", "/api/clientes/**", "/api/consultas/**")
                                .authenticated()
                        .requestMatchers(HttpMethod.GET,
                                "/api/productos/catalogo-venta", "/api/series/**", "/api/metodo-pago/**",
                                "/api/tipo-comprobante/**", "/api/categoria-productos/**",
                                "/api/estado-producto/**", "/api/calidad-producto/**",
                                "/api/turnos-caja/**", "/api/caja/**", "/api/colaboradores/**", "/api/negocio")
                                .authenticated()

                        // ---- Todo lo demás (compras, proveedores, personal, usuarios,
                        //      la lista de productos con precio de compra,
                        //      cambios en productos y catálogos...): solo el dueño
                        .anyRequest().hasRole(DUENO))
                // 401 (sin token o token inválido/vencido) y 403 (sin permiso) con cuerpo JSON
                .exceptionHandling(e -> e.authenticationEntryPoint(SIN_SESION).accessDeniedHandler(SIN_PERMISO))
                .oauth2ResourceServer(o -> o
                        .authenticationEntryPoint(SIN_SESION)
                        .accessDeniedHandler(SIN_PERMISO)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeRoles())));
        return http.build();
    }

    private static final AuthenticationEntryPoint SIN_SESION = (req, res, ex) ->
            RespuestaErrorSeguridad.escribir(req, res, HttpStatus.UNAUTHORIZED,
                    "Tu sesión expiró o no iniciaste sesión. Vuelve a iniciar sesión.");

    private static final AccessDeniedHandler SIN_PERMISO = (req, res, ex) ->
            RespuestaErrorSeguridad.escribir(req, res, HttpStatus.FORBIDDEN,
                    "No tienes permiso para realizar esta acción.");

    // El claim "rol" del token (DUENO, CAJERO...) se convierte en ROLE_DUENO, etc.
    private JwtAuthenticationConverter convertidorDeRoles() {
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(jwt -> {
            String rol = jwt.getClaimAsString("rol");
            return rol == null ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + rol));
        });
        return convertidor;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Clave HMAC para firmar los tokens. En producción definir JWT_SECRET
    // (mínimo 32 caracteres) como variable de entorno. Si no está definida se
    // genera una aleatoria: es segura, pero los tokens dejan de valer cuando
    // el backend se reinicia (hay que volver a iniciar sesión).
    @Bean
    public SecretKey claveJwt(@Value("${app.jwt.secret:}") String secreto) {
        if (secreto == null || secreto.isBlank()) {
            log.warn("JWT_SECRET no está definido: se usa una clave aleatoria (las sesiones se pierden al reiniciar)");
            byte[] aleatoria = new byte[32];
            new SecureRandom().nextBytes(aleatoria);
            return new SecretKeySpec(aleatoria, "HmacSHA256");
        }
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveJwt) {
        return NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }
}

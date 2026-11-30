package pe.edu.unasam.app.service.impl;

import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.app.dto.request.LoginRequestDTO;
import pe.edu.unasam.app.dto.response.LoginResponseDTO;
import pe.edu.unasam.app.entity.Empresas;
import pe.edu.unasam.app.entity.Personas;
import pe.edu.unasam.app.entity.Terceros;
import pe.edu.unasam.app.entity.Usuarios;
import pe.edu.unasam.app.exeption.CredencialesInvalidasExeption;
import pe.edu.unasam.app.repository.ContratosRepository;
import pe.edu.unasam.app.repository.UsuariosRespository;
import pe.edu.unasam.app.service.AuthService;

import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuariosRespository usuariosRespository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final ContratosRepository contratosRepository;

    // Exigir contrato vigente (activo y con la fecha de hoy dentro del rango)
    // para que cajeros y vendedores inicien sesión. El dueño nunca lo necesita.
    // Apagado por defecto: encenderlo (APP_LOGIN_EXIGIR_CONTRATO=true) recién
    // cuando todo el personal tenga su contrato registrado.
    @Value("${app.login.exigir-contrato:false}")
    private boolean exigirContrato;

    @Value("${app.jwt.horas:12}")
    private long horasDeValidez;

    @Override
    @Transactional
    public LoginResponseDTO login(LoginRequestDTO request) {
        // Mismo mensaje si no existe el usuario o si la contraseña está mal:
        // así no se revela qué usuarios existen.
        Usuarios usuario = usuariosRespository.findByUsuario(request.getUsuario().trim())
                .orElseThrow(() -> new CredencialesInvalidasExeption("Usuario o contraseña incorrectos"));

        if (!passwordValida(usuario, request.getPasswd()))
            throw new CredencialesInvalidasExeption("Usuario o contraseña incorrectos");

        // Se avisa solo después de validar la contraseña, para no revelar a
        // un extraño qué usuarios existen
        if (!Boolean.TRUE.equals(usuario.getActivo()))
            throw new CredencialesInvalidasExeption("Tu usuario está deshabilitado. Comunícate con el dueño.");

        if (exigirContrato && !"DUENO".equals(codigoRol(usuario.getRol().getRol()))
                && !contratosRepository.existeContratoActivo(usuario.getIdtercero()))
            throw new CredencialesInvalidasExeption("No tienes un contrato vigente. Comunícate con el dueño.");

        Instant ahora = Instant.now();
        Instant expira = ahora.plus(Duration.ofHours(horasDeValidez));
        LoginResponseDTO datos = mapear(usuario);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(usuario.getUsuario())
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim("idtercero", usuario.getIdtercero())
                .claim("rol", datos.getCodigoRol())
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        datos.setToken(token);
        datos.setExpiraEn(expira);
        return datos;
    }

    // Acepta contraseñas en BCrypt. Si quedara alguna antigua en texto plano,
    // la compara tal cual y la cifra en ese momento (migración transparente).
    private boolean passwordValida(Usuarios usuario, String passwd) {
        String guardada = usuario.getPasswd();
        if (guardada == null) return false;
        if (guardada.startsWith("$2")) return passwordEncoder.matches(passwd, guardada);

        boolean coincide = guardada.equals(passwd);
        if (coincide) usuario.setPasswd(passwordEncoder.encode(passwd));
        return coincide;
    }

    private LoginResponseDTO mapear(Usuarios usuario) {
        Terceros tercero = (Terceros) Hibernate.unproxy(usuario.getTercero());
        String nombre = tercero instanceof Personas p
                ? p.getNombres() + " " + p.getApellidoPa()
                : (tercero instanceof Empresas e ? e.getRazonSocial() : usuario.getUsuario());
        String rol = usuario.getRol() != null ? usuario.getRol().getRol() : "";

        return LoginResponseDTO.builder()
                .idtercero(usuario.getIdtercero())
                .usuario(usuario.getUsuario())
                .nombreCompleto(nombre)
                .rol(rol)
                .codigoRol(codigoRol(rol))
                .build();
    }

    // "Dueño" -> "DUENO", "Cajero" -> "CAJERO" (sin tildes, en mayúsculas)
    public static String codigoRol(String rol) {
        String sinTildes = Normalizer.normalize(rol == null ? "" : rol, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
    }
}

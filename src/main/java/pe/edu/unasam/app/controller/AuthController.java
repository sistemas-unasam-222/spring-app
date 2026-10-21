package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.LoginRequestDTO;
import pe.edu.unasam.app.dto.response.LoginResponseDTO;
import pe.edu.unasam.app.service.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Login del personal: devuelve el token JWT y los datos del usuario
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    // Usuario dueño del token (el front lo usa para validar la sesión guardada)
    @GetMapping("/me")
    public ResponseEntity<LoginResponseDTO> yo(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(authService.usuarioActual(jwt.getSubject()));
    }
}

package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    // Comprueba que el token guardado en el navegador siga siendo válido:
    // 204 si lo es; si venció o la clave cambió, Spring Security responde 401.
    // El frontend lo llama antes de mostrar el panel.
    @GetMapping("/sesion")
    public ResponseEntity<Void> verificarSesion() {
        return ResponseEntity.noContent().build();
    }

}

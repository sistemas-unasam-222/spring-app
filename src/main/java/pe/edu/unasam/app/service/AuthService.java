package pe.edu.unasam.app.service;

import pe.edu.unasam.app.dto.request.LoginRequestDTO;
import pe.edu.unasam.app.dto.response.LoginResponseDTO;

public interface AuthService {
    // Valida usuario y contraseña y devuelve un token JWT con el rol
    LoginResponseDTO login(LoginRequestDTO request);

    // Datos del usuario dueño del token (para recargar la sesión en el front)
    LoginResponseDTO usuarioActual(String usuario);
}

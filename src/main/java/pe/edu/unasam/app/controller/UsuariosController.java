package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.UsuariosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.UsuarioEstadoRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.UsuarioRequestUpdateDTO;
import pe.edu.unasam.app.dto.response.UsuariosResponseDTO;
import pe.edu.unasam.app.service.UsuariosService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/usuarios")

public class UsuariosController {

    private final UsuariosService usuariosService;

    @PostMapping
    public ResponseEntity<UsuariosResponseDTO> registrar(
            @Valid @RequestBody UsuariosRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.registrarUsuario(request));
    }

    @GetMapping
    public ResponseEntity<List<UsuariosResponseDTO>> listar() {
        return ResponseEntity.ok(usuariosService.listar());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UsuariosResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequestUpdateDTO request) {
        return ResponseEntity.ok(usuariosService.actualizarUrusario(id, request));
    }

    // Habilitar o deshabilitar (ej: ya no trabaja aquí). Solo el dueño.
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuariosResponseDTO> cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioEstadoRequestDTO request) {
        return ResponseEntity.ok(usuariosService.cambiarEstado(id, request.getActivo()));
    }





}




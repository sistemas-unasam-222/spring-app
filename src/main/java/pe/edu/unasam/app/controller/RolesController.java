package pe.edu.unasam.app.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unasam.app.entity.Roles;
import pe.edu.unasam.app.repository.RolesRepository;

import java.util.List;

/**
 * Lista los roles del sistema (Dueño, Cajero, Vendedor). La usa la página de
 * Usuarios para el selector de rol. Solo el dueño (ver SecurityConfig).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
public class RolesController {

    private final RolesRepository rolesRepository;

    @GetMapping
    public ResponseEntity<List<Roles>> listar() {
        return ResponseEntity.ok(rolesRepository.findAll());
    }
}

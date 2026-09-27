package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ClientesRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ClientesUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ClientesResponseDTO;
import pe.edu.unasam.app.service.ClientesService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/clientes")
public class ClientesController {

    private final ClientesService clientesService;

    // guardar cliente
    @PostMapping
    public ResponseEntity<ClientesResponseDTO> registrar(
            @Valid @RequestBody ClientesRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientesService.guardarCliente(request));
    }

    // listar clientes
    @GetMapping
    public ResponseEntity<List<ClientesResponseDTO>> listar() {
        return ResponseEntity.ok(clientesService.listarClientes());
    }

    // buscar cliente
    @GetMapping("/{id}")
    public ResponseEntity<ClientesResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(clientesService.buscarPorId(id));
    }

    // actualizar cliente
    @PatchMapping("/{id}")
    public ResponseEntity<ClientesResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClientesUpdateRequestDTO request) {
        return ResponseEntity.ok(clientesService.actualizarCliente(id, request));
    }
}

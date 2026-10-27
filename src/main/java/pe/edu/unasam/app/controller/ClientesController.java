package pe.edu.unasam.app.controller;


import pe.edu.unasam.app.dto.request.ClienteRapidoRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.response.ClientesResponseDTO;
import pe.edu.unasam.app.service.ClientesService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/clientes")
public class ClientesController {

    private final ClientesService clientesService;

    // listar clientes
    @GetMapping
    public ResponseEntity<List<ClientesResponseDTO>> listar() {
        return ResponseEntity.ok(clientesService.listarClientes());
    }

    // buscar cliente por DNI/RUC (404 si ese documento no es cliente)
    @GetMapping("/documento/{documento}")
    public ResponseEntity<ClientesResponseDTO> buscarPorDocumento(@PathVariable String documento) {
        return ResponseEntity.ok(clientesService.buscarPorDocumento(documento));
    }

    // cliente genérico "Cliente varios" (DNI 00000000) para ventas sin DNI
    @GetMapping("/varios")
    public ResponseEntity<ClientesResponseDTO> clienteVarios() {
        return ResponseEntity.ok(clientesService.obtenerClienteVarios());
    }

    // registrar cliente en un paso: crea persona/empresa si no existe y la hace cliente
    @PostMapping("/registro-rapido")
    public ResponseEntity<ClientesResponseDTO> registroRapido(
            @Valid @RequestBody ClienteRapidoRequestDTO request) {
        return ResponseEntity.ok(clientesService.registroRapido(request));
    }

}

package pe.edu.unasam.app.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.ColaboradoresRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.ColaboradoresUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.ColaboradoresResponseDTO;
import pe.edu.unasam.app.service.ColaboradoresService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/colaboradores")
public class ColaboradoresController {

    private final ColaboradoresService colaboradoresService;

    // registrar colaborador
    @PostMapping
    public ResponseEntity<ColaboradoresResponseDTO> registrar(
            @Valid @RequestBody ColaboradoresRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(colaboradoresService.registrarColaborador(request));
    }

    // mostrar colaboradores
    @GetMapping
    public ResponseEntity<List<ColaboradoresResponseDTO>> listar() {
        return ResponseEntity.ok(colaboradoresService.listarColaboradores());
    }

    // optener colaborador por id
    @GetMapping("/{id}")
    public ResponseEntity<ColaboradoresResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(colaboradoresService.buscarColaboradorPorId(id));
    }

    // actualizar un colaborador
    @PatchMapping("/{id}")
    public ResponseEntity<ColaboradoresResponseDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ColaboradoresUpdateRequestDTO request) {
        return ResponseEntity.ok(colaboradoresService.actualizarColaborador(id, request));
    }
}

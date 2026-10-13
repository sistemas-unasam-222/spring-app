package pe.edu.unasam.app.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.app.dto.request.CargosRequestDTO;
import pe.edu.unasam.app.dto.requestUpdate.CargosUpdateRequestDTO;
import pe.edu.unasam.app.dto.response.CargosResponseDTO;
import pe.edu.unasam.app.service.CargosService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cargos")
public class CargosController {

    private final CargosService cargosService;

    @PostMapping
    public ResponseEntity<CargosResponseDTO> registrar(@Valid @RequestBody CargosRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cargosService.registrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<CargosResponseDTO>> listar() {
        return ResponseEntity.ok(cargosService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CargosResponseDTO> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(cargosService.obtener(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CargosResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CargosUpdateRequestDTO dto) {
        return ResponseEntity.ok(cargosService.actualizar(id, dto));
    }


    /*
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        cargosService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
     */


}
